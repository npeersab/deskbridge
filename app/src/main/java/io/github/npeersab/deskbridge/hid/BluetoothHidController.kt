package io.github.npeersab.deskbridge.hid

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothClass
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothHidDevice
import android.bluetooth.BluetoothHidDeviceAppSdpSettings
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.Executors

data class PairedHost(
    val name: String,
    val address: String,
    val isComputer: Boolean
)

data class DiscoveredHost(
    val name: String,
    val address: String,
    val isComputer: Boolean,
    val bondState: Int
)

data class HostLedState(
    val numLock: Boolean = false,
    val capsLock: Boolean = false,
    val scrollLock: Boolean = false
)

data class HidDiagnostics(
    val androidSdk: Int = Build.VERSION.SDK_INT,
    val hasProfileProxy: Boolean = false,
    val isAppRegistered: Boolean = false,
    val isScanning: Boolean = false,
    val lastEvent: String = "Initializing…"
)

sealed interface ConnectionState {
    data object BluetoothUnavailable : ConnectionState
    data object UnsupportedOs : ConnectionState
    data object PermissionsRequired : ConnectionState
    data object BluetoothDisabled : ConnectionState
    data class Disconnected(
        val isHidAppRegistered: Boolean = false,
        val isDiscoverable: Boolean = false
    ) : ConnectionState
    data class Connecting(val host: PairedHost) : ConnectionState
    data class Connected(val host: PairedHost) : ConnectionState
    data class Error(val message: String, val isStalePairingSuspected: Boolean = false) : ConnectionState
}

/**
 * Manages the Android BluetoothHidDevice profile proxy, SDP registration,
 * nearby device discovery, host pairing/connection lifecycle, and HID report dispatch.
 */
class BluetoothHidController(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val callbackExecutor = Executors.newSingleThreadExecutor()

    private val bluetoothManager: BluetoothManager? =
        context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
    private val bluetoothAdapter: BluetoothAdapter? = bluetoothManager?.adapter

    private val _connectionState = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected())
    val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()

    private val _pairedHosts = MutableStateFlow<List<PairedHost>>(emptyList())
    val pairedHosts: StateFlow<List<PairedHost>> = _pairedHosts.asStateFlow()

    private val _discoveredHosts = MutableStateFlow<List<DiscoveredHost>>(emptyList())
    val discoveredHosts: StateFlow<List<DiscoveredHost>> = _discoveredHosts.asStateFlow()

    private val _hostLedState = MutableStateFlow(HostLedState())
    val hostLedState: StateFlow<HostLedState> = _hostLedState.asStateFlow()

    private val _isDiscoverable = MutableStateFlow(false)
    val isDiscoverable: StateFlow<Boolean> = _isDiscoverable.asStateFlow()

    private val _diagnostics = MutableStateFlow(HidDiagnostics())
    val diagnostics: StateFlow<HidDiagnostics> = _diagnostics.asStateFlow()

    private val _hidActivityPulse = MutableSharedFlow<String>(extraBufferCapacity = 16)
    val hidActivityPulse: SharedFlow<String> = _hidActivityPulse.asSharedFlow()

    private var hidDevice: BluetoothHidDevice? = null
    private var connectedDevice: BluetoothDevice? = null
    private var connectingAddress: String? = null
    private var isAutoConnectAttempt: Boolean = false
    private var connectAttemptStartMs: Long = 0L
    private var connectTimeoutJob: Job? = null
    private var isAppRegistered = false
    private var isRegisteringProxy = false
    private var receiverRegistered = false

    private val btReceiver = object : BroadcastReceiver() {
        @SuppressLint("MissingPermission")
        override fun onReceive(ctx: Context?, intent: Intent?) {
            when (intent?.action) {
                BluetoothAdapter.ACTION_STATE_CHANGED -> {
                    val state = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR)
                    if (state == BluetoothAdapter.STATE_ON) {
                        updateDiag(lastEvent = "Bluetooth turned ON")
                        refreshState()
                    } else if (state == BluetoothAdapter.STATE_OFF || state == BluetoothAdapter.STATE_TURNING_OFF) {
                        connectTimeoutJob?.cancel()
                        connectedDevice = null
                        connectingAddress = null
                        isAppRegistered = false
                        _discoveredHosts.value = emptyList()
                        updateDiag(
                            hasProfileProxy = hidDevice != null,
                            isAppRegistered = false,
                            isScanning = false,
                            lastEvent = "Bluetooth turned OFF"
                        )
                        _connectionState.value = ConnectionState.BluetoothDisabled
                    }
                }
                BluetoothAdapter.ACTION_SCAN_MODE_CHANGED -> {
                    val scanMode = intent.getIntExtra(
                        BluetoothAdapter.EXTRA_SCAN_MODE,
                        BluetoothAdapter.SCAN_MODE_NONE
                    )
                    val discoverable = scanMode == BluetoothAdapter.SCAN_MODE_CONNECTABLE_DISCOVERABLE
                    _isDiscoverable.value = discoverable
                    val current = _connectionState.value
                    if (current is ConnectionState.Disconnected) {
                        _connectionState.value = current.copy(isDiscoverable = discoverable)
                    }
                    updateDiag(lastEvent = if (discoverable) "Phone is discoverable" else "Discoverable ended")
                }
                BluetoothAdapter.ACTION_DISCOVERY_STARTED -> {
                    updateDiag(isScanning = true, lastEvent = "Scanning for nearby PCs…")
                }
                BluetoothAdapter.ACTION_DISCOVERY_FINISHED -> {
                    updateDiag(isScanning = false, lastEvent = "Scan finished (${_discoveredHosts.value.size} found)")
                }
                BluetoothDevice.ACTION_FOUND -> {
                    val device = extractBluetoothDevice(intent) ?: return
                    if (!hasRequiredPermissions()) return
                    val name = device.name?.takeIf { it.isNotBlank() } ?: return
                    val majorClass = device.bluetoothClass?.majorDeviceClass
                    val isComputer = majorClass == BluetoothClass.Device.Major.COMPUTER
                    val entry = DiscoveredHost(
                        name = name,
                        address = device.address,
                        isComputer = isComputer,
                        bondState = device.bondState
                    )
                    val updated = (_discoveredHosts.value.filterNot { it.address == entry.address } + entry)
                        .sortedWith(compareByDescending<DiscoveredHost> { it.isComputer }.thenBy { it.name.lowercase() })
                    _discoveredHosts.value = updated
                }
                BluetoothDevice.ACTION_BOND_STATE_CHANGED -> {
                    val device = extractBluetoothDevice(intent)
                    val bondState = intent.getIntExtra(BluetoothDevice.EXTRA_BOND_STATE, BluetoothDevice.BOND_NONE)
                    refreshPairedHosts()
                    if (device != null && hasRequiredPermissions()) {
                        _discoveredHosts.value = _discoveredHosts.value.map {
                            if (it.address == device.address) it.copy(bondState = bondState) else it
                        }
                    }
                    if (bondState == BluetoothDevice.BOND_BONDED && device != null) {
                        updateDiag(lastEvent = "Paired with ${device.safeName()}")
                        if (connectedDevice == null && isAppRegistered) {
                            scope.launch {
                                delay(650)
                                if (connectedDevice == null && connectingAddress == null) {
                                    connectToHost(device.address)
                                }
                            }
                        }
                    } else if (bondState == BluetoothDevice.BOND_BONDING && device != null) {
                        updateDiag(lastEvent = "Pairing with ${device.safeName()}…")
                    }
                }
                BluetoothHidDevice.ACTION_CONNECTION_STATE_CHANGED -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        val device = extractBluetoothDevice(intent)
                        val state = intent.getIntExtra(
                            BluetoothProfile.EXTRA_STATE,
                            BluetoothProfile.STATE_DISCONNECTED
                        )
                        handleHidConnectionChanged(device, state)
                    }
                }
            }
        }
    }

    init {
        registerReceivers()
        refreshState()
    }

    fun requiredPermissions(): Array<String> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_ADVERTISE
            )
        } else {
            arrayOf(
                Manifest.permission.BLUETOOTH,
                Manifest.permission.BLUETOOTH_ADMIN,
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        }
    }

    fun hasRequiredPermissions(): Boolean {
        return requiredPermissions().all { permission ->
            ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
        }
    }

    @SuppressLint("MissingPermission")
    fun refreshState() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            _connectionState.value = ConnectionState.UnsupportedOs
            updateDiag(lastEvent = "Android 9+ required for Bluetooth HID")
            return
        }
        if (bluetoothAdapter == null) {
            _connectionState.value = ConnectionState.BluetoothUnavailable
            updateDiag(lastEvent = "No Bluetooth adapter detected")
            return
        }
        if (!hasRequiredPermissions()) {
            _connectionState.value = ConnectionState.PermissionsRequired
            updateDiag(lastEvent = "Waiting for Nearby Devices permission")
            return
        }
        if (!bluetoothAdapter.isEnabled) {
            _connectionState.value = ConnectionState.BluetoothDisabled
            updateDiag(lastEvent = "Bluetooth adapter disabled")
            return
        }

        _isDiscoverable.value =
            bluetoothAdapter.scanMode == BluetoothAdapter.SCAN_MODE_CONNECTABLE_DISCOVERABLE
        refreshPairedHosts()

        val hid = hidDevice
        if (hid == null) {
            _connectionState.value = ConnectionState.Disconnected(
                isHidAppRegistered = false,
                isDiscoverable = _isDiscoverable.value
            )
            initializeProfile()
        } else {
            val activeConnected = runCatching {
                hid.getDevicesMatchingConnectionStates(intArrayOf(BluetoothProfile.STATE_CONNECTED))
            }.getOrDefault(emptyList()).firstOrNull()

            if (activeConnected != null) {
                connectedDevice = activeConnected
                connectingAddress = null
                _connectionState.value = ConnectionState.Connected(activeConnected.toPairedHost())
                updateDiag(
                    hasProfileProxy = true,
                    isAppRegistered = isAppRegistered,
                    lastEvent = "Connected to ${activeConnected.safeName()}"
                )
            } else if (connectedDevice == null && connectingAddress == null) {
                if (!isAppRegistered) {
                    registerHidApp(hid, retryOnFail = true)
                }
                _connectionState.value = ConnectionState.Disconnected(
                    isHidAppRegistered = isAppRegistered,
                    isDiscoverable = _isDiscoverable.value
                )
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun refreshPairedHosts() {
        val adapter = bluetoothAdapter ?: return
        if (!hasRequiredPermissions()) return
        val bonded = adapter.bondedDevices.orEmpty()
        _pairedHosts.value = bonded
            .map { device ->
                val majorClass = device.bluetoothClass?.majorDeviceClass
                val isComputer = majorClass == BluetoothClass.Device.Major.COMPUTER
                PairedHost(
                    name = device.safeName(),
                    address = device.address,
                    isComputer = isComputer
                )
            }
            .sortedWith(compareByDescending<PairedHost> { it.isComputer }.thenBy { it.name.lowercase() })
    }

    @SuppressLint("MissingPermission")
    fun startNearbyScan() {
        val adapter = bluetoothAdapter ?: return
        if (!hasRequiredPermissions() || !adapter.isEnabled) {
            refreshState()
            return
        }
        _discoveredHosts.value = emptyList()
        if (adapter.isDiscovering) {
            adapter.cancelDiscovery()
        }
        val started = adapter.startDiscovery()
        updateDiag(
            isScanning = started,
            lastEvent = if (started) "Scanning for nearby PCs…" else "Could not start Bluetooth scan (check Location toggle)"
        )
        if (!started) {
            _connectionState.value = ConnectionState.Error(
                "Could not start nearby Bluetooth scan. Make sure Location is enabled or use Make Discoverable to pair from your PC."
            )
        }
    }

    @SuppressLint("MissingPermission")
    fun stopNearbyScan() {
        val adapter = bluetoothAdapter ?: return
        if (!hasRequiredPermissions()) return
        if (adapter.isDiscovering) {
            adapter.cancelDiscovery()
        }
        updateDiag(isScanning = false)
    }

    @SuppressLint("MissingPermission")
    fun pairWithHost(address: String) {
        val adapter = bluetoothAdapter ?: return
        if (!hasRequiredPermissions()) return
        stopNearbyScan()
        val device = runCatching { adapter.getRemoteDevice(address) }.getOrNull() ?: return
        if (device.bondState == BluetoothDevice.BOND_BONDED) {
            connectToHost(address)
            return
        }
        val started = device.createBond()
        updateDiag(
            lastEvent = if (started) "Pairing with ${device.safeName()}…" else "Pairing request failed"
        )
        if (!started) {
            _connectionState.value = ConnectionState.Error(
                "Could not initiate pairing with ${device.safeName()}. Try pairing from Windows via Make Discoverable."
            )
        }
    }

    @SuppressLint("MissingPermission")
    fun reRegisterHidProfile() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return
        val hid = hidDevice
        if (hid == null) {
            initializeProfile()
            return
        }
        scope.launch {
            runCatching { hid.unregisterApp() }
            isAppRegistered = false
            updateDiag(hasProfileProxy = true, isAppRegistered = false, lastEvent = "Re-registering HID profile…")
            delay(250)
            registerHidApp(hid, retryOnFail = true)
        }
    }

    @SuppressLint("MissingPermission")
    private fun initializeProfile() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            _connectionState.value = ConnectionState.UnsupportedOs
            return
        }
        val adapter = bluetoothAdapter ?: return
        if (!hasRequiredPermissions() || !adapter.isEnabled || isRegisteringProxy) return

        isRegisteringProxy = true
        updateDiag(lastEvent = "Binding Android HID_DEVICE profile…")
        val proxyRequested = adapter.getProfileProxy(context, object : BluetoothProfile.ServiceListener {
            @RequiresApi(Build.VERSION_CODES.P)
            override fun onServiceConnected(profile: Int, proxy: BluetoothProfile) {
                if (profile == BluetoothProfile.HID_DEVICE) {
                    scope.launch {
                        isRegisteringProxy = false
                        val hid = proxy as BluetoothHidDevice
                        hidDevice = hid
                        updateDiag(hasProfileProxy = true, lastEvent = "HID profile bound; registering keyboard/mouse…")
                        registerHidApp(hid, retryOnFail = true)
                    }
                }
            }

            override fun onServiceDisconnected(profile: Int) {
                if (profile == BluetoothProfile.HID_DEVICE) {
                    scope.launch {
                        isRegisteringProxy = false
                        connectTimeoutJob?.cancel()
                        hidDevice = null
                        connectedDevice = null
                        connectingAddress = null
                        isAppRegistered = false
                        updateDiag(hasProfileProxy = false, isAppRegistered = false, lastEvent = "HID profile disconnected")
                        _connectionState.value = ConnectionState.Disconnected(isHidAppRegistered = false)
                    }
                }
            }
        }, BluetoothProfile.HID_DEVICE)

        if (!proxyRequested) {
            isRegisteringProxy = false
            updateDiag(lastEvent = "getProfileProxy(HID_DEVICE) returned false")
        }
    }

    @RequiresApi(Build.VERSION_CODES.P)
    @SuppressLint("MissingPermission")
    private fun registerHidApp(hid: BluetoothHidDevice, retryOnFail: Boolean) {
        if (!hasRequiredPermissions()) return
        val sdp = BluetoothHidDeviceAppSdpSettings(
            "DeskBridge Remote",
            "Wireless Keyboard & Precision Mouse",
            "DeskBridge",
            BluetoothHidDevice.SUBCLASS1_COMBO,
            HidConstants.COMPOSITE_HID_DESCRIPTOR
        )
        val callback = object : BluetoothHidDevice.Callback() {
            override fun onAppStatusChanged(pluggedDevice: BluetoothDevice?, registered: Boolean) {
                scope.launch {
                    isAppRegistered = registered
                    updateDiag(
                        hasProfileProxy = true,
                        isAppRegistered = registered,
                        lastEvent = if (registered) "HID keyboard & mouse ready" else "HID app unregistered"
                    )
                    if (registered) {
                        val active = pluggedDevice?.takeIf {
                            hid.getConnectionState(it) == BluetoothProfile.STATE_CONNECTED
                        } ?: hid.getDevicesMatchingConnectionStates(
                            intArrayOf(BluetoothProfile.STATE_CONNECTED)
                        ).firstOrNull()

                        if (active != null) {
                            connectedDevice = active
                            connectingAddress = null
                            connectTimeoutJob?.cancel()
                            _connectionState.value = ConnectionState.Connected(active.toPairedHost())
                            updateDiag(lastEvent = "Connected to ${active.safeName()}")
                        } else if (connectedDevice == null && connectingAddress == null) {
                            _connectionState.value = ConnectionState.Disconnected(
                                isHidAppRegistered = true,
                                isDiscoverable = _isDiscoverable.value
                            )
                        }
                    } else {
                        connectedDevice = null
                        connectingAddress = null
                        _connectionState.value = ConnectionState.Disconnected(
                            isHidAppRegistered = false,
                            isDiscoverable = _isDiscoverable.value
                        )
                    }
                }
            }

            override fun onConnectionStateChanged(device: BluetoothDevice?, state: Int) {
                scope.launch {
                    handleHidConnectionChanged(device, state)
                }
            }

            override fun onSetReport(device: BluetoothDevice?, type: Byte, id: Byte, data: ByteArray?) {
                scope.launch { handleHostLedOutput(id, data) }
            }

            override fun onInterruptData(device: BluetoothDevice?, reportId: Byte, data: ByteArray?) {
                scope.launch { handleHostLedOutput(reportId, data) }
            }
        }

        // Pass null QoS for maximum compatibility across MediaTek/Qualcomm Android 14-17 stacks & Windows 11
        val accepted = hid.registerApp(sdp, null, null, callbackExecutor, callback)
        if (!accepted) {
            updateDiag(isAppRegistered = false, lastEvent = "registerApp() rejected — retrying…")
            if (retryOnFail) {
                scope.launch {
                    runCatching { hid.unregisterApp() }
                    delay(350)
                    registerHidApp(hid, retryOnFail = false)
                }
            } else {
                _connectionState.value = ConnectionState.Error(
                    "Android could not register the Bluetooth HID profile. Another Bluetooth input app may be active, or toggle Bluetooth off and on."
                )
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.P)
    @SuppressLint("MissingPermission")
    private fun handleHidConnectionChanged(device: BluetoothDevice?, state: Int) {
        when (state) {
            BluetoothProfile.STATE_CONNECTED -> {
                connectTimeoutJob?.cancel()
                if (device != null) {
                    connectedDevice = device
                    connectingAddress = null
                    _connectionState.value = ConnectionState.Connected(device.toPairedHost())
                    updateDiag(lastEvent = "Connected to ${device.safeName()}")
                }
            }
            BluetoothProfile.STATE_CONNECTING -> {
                if (device != null) {
                    connectingAddress = device.address
                    _connectionState.value = ConnectionState.Connecting(device.toPairedHost())
                    updateDiag(lastEvent = "Connecting to ${device.safeName()}…")
                }
            }
            BluetoothProfile.STATE_DISCONNECTED -> {
                val devAddr = device?.address
                val wasConnectingThis = connectingAddress != null && (devAddr == null || connectingAddress == devAddr)
                val wasConnectedThis = connectedDevice != null && (devAddr == null || connectedDevice?.address == devAddr)

                if (wasConnectingThis) {
                    connectTimeoutJob?.cancel()
                    val elapsedMs = System.currentTimeMillis() - connectAttemptStartMs
                    val wasAuto = isAutoConnectAttempt
                    connectingAddress = null
                    isAutoConnectAttempt = false
                    connectedDevice = null
                    val rapidRejection = elapsedMs < 4500L
                    if (wasAuto && !rapidRejection) {
                        updateDiag(lastEvent = "Last PC unreachable — tap Pair PC to connect")
                        _connectionState.value = ConnectionState.Disconnected(
                            isHidAppRegistered = isAppRegistered,
                            isDiscoverable = _isDiscoverable.value
                        )
                    } else {
                        updateDiag(lastEvent = "PC rejected or closed HID link (${elapsedMs}ms)")
                        _connectionState.value = ConnectionState.Error(
                            message = if (rapidRejection) {
                                "Your PC rejected the HID connection. If you previously paired this phone and PC before opening DeskBridge, Windows cached the old profile without keyboard/mouse support. Remove the device from Windows Bluetooth settings and unpair it on your phone, then pair again while DeskBridge is open."
                            } else {
                                "Could not complete Bluetooth HID connection to ${device?.safeName() ?: "PC"}. Make sure Bluetooth is active on your PC and retry."
                            },
                            isStalePairingSuspected = rapidRejection
                        )
                    }
                } else if (wasConnectedThis) {
                    connectTimeoutJob?.cancel()
                    connectedDevice = null
                    _hostLedState.value = HostLedState()
                    _connectionState.value = ConnectionState.Disconnected(
                        isHidAppRegistered = isAppRegistered,
                        isDiscoverable = _isDiscoverable.value
                    )
                    updateDiag(lastEvent = "Disconnected from ${device?.safeName() ?: "PC"}")
                }
            }
        }
    }

    private fun handleHostLedOutput(reportId: Byte, data: ByteArray?) {
        if (reportId.toInt() == HidConstants.REPORT_ID_KEYBOARD && data != null && data.isNotEmpty()) {
            val leds = data[0].toInt()
            _hostLedState.value = HostLedState(
                numLock = (leds and 0x01) != 0,
                capsLock = (leds and 0x02) != 0,
                scrollLock = (leds and 0x04) != 0
            )
        }
    }

    @SuppressLint("MissingPermission")
    fun connectToHost(address: String, isAutoConnect: Boolean = false) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return
        val adapter = bluetoothAdapter ?: return
        stopNearbyScan()
        val hid = hidDevice
        if (hid == null || !isAppRegistered) {
            initializeProfile()
            if (!isAutoConnect) {
                _connectionState.value = ConnectionState.Error("HID profile initializing—wait 1 second and tap Connect again.")
            }
            return
        }
        if (!hasRequiredPermissions()) {
            _connectionState.value = ConnectionState.PermissionsRequired
            return
        }
        val device = runCatching { adapter.getRemoteDevice(address) }.getOrNull()
        if (device == null) {
            if (!isAutoConnect) {
                _connectionState.value = ConnectionState.Error("Could not find Bluetooth device $address.")
            }
            return
        }
        if (hid.getConnectionState(device) == BluetoothProfile.STATE_CONNECTED) {
            connectedDevice = device
            connectingAddress = null
            isAutoConnectAttempt = false
            _connectionState.value = ConnectionState.Connected(device.toPairedHost())
            updateDiag(lastEvent = "Already connected to ${device.safeName()}")
            return
        }

        connectingAddress = address
        isAutoConnectAttempt = isAutoConnect
        connectAttemptStartMs = System.currentTimeMillis()
        _connectionState.value = ConnectionState.Connecting(device.toPairedHost())
        updateDiag(
            lastEvent = if (isAutoConnect) {
                "Auto-connecting to ${device.safeName()}…"
            } else {
                "Calling hid.connect(${device.safeName()})…"
            }
        )

        val started = hid.connect(device)
        if (!started) {
            connectingAddress = null
            isAutoConnectAttempt = false
            updateDiag(lastEvent = "hid.connect() returned false")
            if (isAutoConnect) {
                _connectionState.value = ConnectionState.Disconnected(
                    isHidAppRegistered = isAppRegistered,
                    isDiscoverable = _isDiscoverable.value
                )
            } else {
                _connectionState.value = ConnectionState.Error(
                    "Connection request rejected by Android Bluetooth stack. Try tapping Re-register HID below or re-pair with your PC.",
                    isStalePairingSuspected = true
                )
            }
            return
        }

        connectTimeoutJob?.cancel()
        connectTimeoutJob = scope.launch {
            delay(10_000L)
            if (connectingAddress == address && connectedDevice == null) {
                connectingAddress = null
                isAutoConnectAttempt = false
                if (isAutoConnect) {
                    updateDiag(lastEvent = "Auto-connect timed out (${device.safeName()} offline?)")
                    _connectionState.value = ConnectionState.Disconnected(
                        isHidAppRegistered = isAppRegistered,
                        isDiscoverable = _isDiscoverable.value
                    )
                } else {
                    updateDiag(lastEvent = "Connection timed out after 10s")
                    _connectionState.value = ConnectionState.Error(
                        "Connection timed out waiting for ${device.safeName()}. If your PC was paired before opening DeskBridge, forget the pairing on both PC and phone and pair again.",
                        isStalePairingSuspected = true
                    )
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun disconnect() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return
        val hid = hidDevice ?: return
        val device = connectedDevice ?: return
        if (!hasRequiredPermissions()) return
        connectTimeoutJob?.cancel()
        connectingAddress = null
        hid.disconnect(device)
        connectedDevice = null
        _hostLedState.value = HostLedState()
        _connectionState.value = ConnectionState.Disconnected(
            isHidAppRegistered = isAppRegistered,
            isDiscoverable = _isDiscoverable.value
        )
        updateDiag(lastEvent = "Disconnected")
    }

    @SuppressLint("MissingPermission")
    fun sendMouseReport(
        buttonsMask: Int,
        totalDx: Int,
        totalDy: Int,
        totalVWheel: Int = 0,
        totalHWheel: Int = 0
    ) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return
        val hid = hidDevice ?: return
        val device = connectedDevice ?: return
        if (!hasRequiredPermissions()) return

        val packets = HidReportEncoder.splitMouseDeltas(
            buttonsMask = buttonsMask,
            totalDx = totalDx,
            totalDy = totalDy,
            totalVWheel = totalVWheel,
            totalHWheel = totalHWheel
        )
        for (packet in packets) {
            hid.sendReport(device, HidConstants.REPORT_ID_MOUSE, packet)
        }
        _hidActivityPulse.tryEmit("MOUSE")
    }

    @SuppressLint("MissingPermission")
    fun sendKeyDown(modifierMask: Int, keyCode: Int) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return
        val hid = hidDevice ?: return
        val device = connectedDevice ?: return
        if (!hasRequiredPermissions()) return

        val report = HidReportEncoder.buildKeyboardReport(modifierMask, keyCode)
        hid.sendReport(device, HidConstants.REPORT_ID_KEYBOARD, report)
        _hidActivityPulse.tryEmit("KEY")
    }

    @SuppressLint("MissingPermission")
    fun sendKeyUp(retainedModifierMask: Int = 0) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return
        val hid = hidDevice ?: return
        val device = connectedDevice ?: return
        if (!hasRequiredPermissions()) return

        val report = HidReportEncoder.buildKeyboardReport(retainedModifierMask)
        hid.sendReport(device, HidConstants.REPORT_ID_KEYBOARD, report)
    }

    fun sendKeyTap(modifierMask: Int, keyCode: Int, retainedModifierMask: Int = 0) {
        _hidActivityPulse.tryEmit(
            HidKeyCodes.formatShortcutBadge(modifierMask, keyCode, false, 0)
        )
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P || connectedDevice == null) return
        scope.launch {
            sendKeyDown(modifierMask, keyCode)
            delay(18)
            sendKeyUp(retainedModifierMask)
        }
    }

    fun sendTextString(text: String) {
        if (text.isEmpty()) return
        _hidActivityPulse.tryEmit("TEXT(${text.length})")
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P || connectedDevice == null) return
        scope.launch {
            for (ch in text) {
                val mapped = HidKeyCodes.charToHidKey(ch) ?: continue
                sendKeyDown(mapped.first, mapped.second)
                delay(14)
                sendKeyUp(0)
                delay(12)
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun sendConsumerTap(usageId: Int) {
        _hidActivityPulse.tryEmit(
            HidKeyCodes.formatShortcutBadge(0, 0, true, usageId)
        )
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return
        val hid = hidDevice ?: return
        val device = connectedDevice ?: return
        if (!hasRequiredPermissions()) return

        scope.launch {
            hid.sendReport(device, HidConstants.REPORT_ID_CONSUMER, HidReportEncoder.buildConsumerReport(usageId))
            delay(24)
            hid.sendReport(device, HidConstants.REPORT_ID_CONSUMER, HidReportEncoder.buildConsumerReport(0))
        }
    }

    @SuppressLint("MissingPermission")
    private fun BluetoothDevice.safeName(): String =
        runCatching { name }.getOrNull()?.takeIf { it.isNotBlank() } ?: "Bluetooth Device"

    @SuppressLint("MissingPermission")
    private fun BluetoothDevice.toPairedHost(): PairedHost {
        val major = runCatching { bluetoothClass?.majorDeviceClass }.getOrNull()
        return PairedHost(
            name = safeName(),
            address = address,
            isComputer = major == BluetoothClass.Device.Major.COMPUTER
        )
    }

    private fun extractBluetoothDevice(intent: Intent): BluetoothDevice? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
        }
    }

    private fun updateDiag(
        hasProfileProxy: Boolean = _diagnostics.value.hasProfileProxy,
        isAppRegistered: Boolean = _diagnostics.value.isAppRegistered,
        isScanning: Boolean = _diagnostics.value.isScanning,
        lastEvent: String = _diagnostics.value.lastEvent
    ) {
        _diagnostics.value = _diagnostics.value.copy(
            hasProfileProxy = hasProfileProxy,
            isAppRegistered = isAppRegistered,
            isScanning = isScanning,
            lastEvent = lastEvent
        )
    }

    private fun registerReceivers() {
        if (receiverRegistered) return
        val filter = IntentFilter().apply {
            addAction(BluetoothAdapter.ACTION_STATE_CHANGED)
            addAction(BluetoothAdapter.ACTION_SCAN_MODE_CHANGED)
            addAction(BluetoothAdapter.ACTION_DISCOVERY_STARTED)
            addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED)
            addAction(BluetoothDevice.ACTION_FOUND)
            addAction(BluetoothDevice.ACTION_BOND_STATE_CHANGED)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                addAction(BluetoothHidDevice.ACTION_CONNECTION_STATE_CHANGED)
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(btReceiver, filter, Context.RECEIVER_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            context.registerReceiver(btReceiver, filter)
        }
        receiverRegistered = true
    }

    @SuppressLint("MissingPermission")
    fun close() {
        connectTimeoutJob?.cancel()
        if (receiverRegistered) {
            runCatching { context.unregisterReceiver(btReceiver) }
            receiverRegistered = false
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            hidDevice?.let { hid ->
                if (hasRequiredPermissions()) {
                    runCatching { hid.unregisterApp() }
                }
                bluetoothAdapter?.closeProfileProxy(BluetoothProfile.HID_DEVICE, hid)
            }
        }
        callbackExecutor.shutdownNow()
        scope.cancel()
    }
}
