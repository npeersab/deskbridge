package io.github.npeersab.deskbridge.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.github.npeersab.deskbridge.data.ControlSettings
import io.github.npeersab.deskbridge.data.DeskBridgeDatabase
import io.github.npeersab.deskbridge.data.MacroEntity
import io.github.npeersab.deskbridge.data.MacroRepository
import io.github.npeersab.deskbridge.data.SettingsRepository
import io.github.npeersab.deskbridge.hid.BluetoothHidController
import io.github.npeersab.deskbridge.hid.ConnectionState
import io.github.npeersab.deskbridge.hid.DiscoveredHost
import io.github.npeersab.deskbridge.hid.HidConstants
import io.github.npeersab.deskbridge.hid.HidDiagnostics
import io.github.npeersab.deskbridge.hid.HidKeyCodes
import io.github.npeersab.deskbridge.hid.HostLedState
import io.github.npeersab.deskbridge.hid.PairedHost
import io.github.npeersab.deskbridge.ui.theme.ThemeMode
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.hypot

enum class ModifierMode {
    OFF,
    LATCHED,
    LOCKED
}

data class ModifierStates(
    val ctrl: ModifierMode = ModifierMode.OFF,
    val alt: ModifierMode = ModifierMode.OFF,
    val shift: ModifierMode = ModifierMode.OFF,
    val win: ModifierMode = ModifierMode.OFF
) {
    fun toBitmask(): Int {
        var mask = 0
        if (ctrl != ModifierMode.OFF) mask = mask or HidKeyCodes.MOD_LEFT_CTRL
        if (alt != ModifierMode.OFF) mask = mask or HidKeyCodes.MOD_LEFT_ALT
        if (shift != ModifierMode.OFF) mask = mask or HidKeyCodes.MOD_LEFT_SHIFT
        if (win != ModifierMode.OFF) mask = mask or HidKeyCodes.MOD_LEFT_GUI
        return mask
    }

    fun retainedBitmask(): Int {
        var mask = 0
        if (ctrl == ModifierMode.LOCKED) mask = mask or HidKeyCodes.MOD_LEFT_CTRL
        if (alt == ModifierMode.LOCKED) mask = mask or HidKeyCodes.MOD_LEFT_ALT
        if (shift == ModifierMode.LOCKED) mask = mask or HidKeyCodes.MOD_LEFT_SHIFT
        if (win == ModifierMode.LOCKED) mask = mask or HidKeyCodes.MOD_LEFT_GUI
        return mask
    }

    fun clearLatched(): ModifierStates = copy(
        ctrl = if (ctrl == ModifierMode.LATCHED) ModifierMode.OFF else ctrl,
        alt = if (alt == ModifierMode.LATCHED) ModifierMode.OFF else alt,
        shift = if (shift == ModifierMode.LATCHED) ModifierMode.OFF else shift,
        win = if (win == ModifierMode.LATCHED) ModifierMode.OFF else win
    )
}

enum class ModifierKey {
    CTRL, ALT, SHIFT, WIN
}

class DeskBridgeViewModel(application: Application) : AndroidViewModel(application) {

    val hidController = BluetoothHidController(application.applicationContext)
    private val database = DeskBridgeDatabase.getInstance(application.applicationContext)
    private val macroRepository = MacroRepository(database.macroDao())
    private val settingsRepository = SettingsRepository(application.applicationContext)

    val connectionState: StateFlow<ConnectionState> = hidController.connectionState
    val pairedHosts: StateFlow<List<PairedHost>> = hidController.pairedHosts
    val discoveredHosts: StateFlow<List<DiscoveredHost>> = hidController.discoveredHosts
    val hostLedState: StateFlow<HostLedState> = hidController.hostLedState
    val isDiscoverable: StateFlow<Boolean> = hidController.isDiscoverable
    val diagnostics: StateFlow<HidDiagnostics> = hidController.diagnostics

    val macros: StateFlow<List<MacroEntity>> = macroRepository.allMacros.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val settings: StateFlow<ControlSettings> = settingsRepository.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ControlSettings()
    )

    private val _modifierStates = MutableStateFlow(ModifierStates())
    val modifierStates: StateFlow<ModifierStates> = _modifierStates.asStateFlow()

    private val _isFnActive = MutableStateFlow(false)
    val isFnActive: StateFlow<Boolean> = _isFnActive.asStateFlow()

    private val _activeMouseButtons = MutableStateFlow(0)
    val activeMouseButtons: StateFlow<Int> = _activeMouseButtons.asStateFlow()

    private val _lastPacketLabel = MutableStateFlow<String?>(null)
    val lastPacketLabel: StateFlow<String?> = _lastPacketLabel.asStateFlow()

    private var pulseClearJob: Job? = null
    private var hasAttemptedAutoConnect = false
    private var pointerAccumX = 0f
    private var pointerAccumY = 0f
    private var scrollAccumX = 0f
    private var scrollAccumY = 0f

    init {
        viewModelScope.launch {
            macroRepository.ensureStarterMacrosSeeded()
        }
        viewModelScope.launch {
            hidController.hidActivityPulse.collect { label ->
                _lastPacketLabel.value = label
                pulseClearJob?.cancel()
                pulseClearJob = launch {
                    delay(900)
                    _lastPacketLabel.value = null
                }
            }
        }
        viewModelScope.launch {
            connectionState.collect { state ->
                if (state is ConnectionState.Connected) {
                    settingsRepository.saveLastDeviceAddress(state.host.address)
                }
            }
        }
        viewModelScope.launch {
            combine(
                settingsRepository.settingsFlow,
                connectionState,
                pairedHosts
            ) { prefs, state, hosts ->
                Triple(prefs.lastDeviceAddress, state, hosts)
            }.collect { (lastAddress, state, hosts) ->
                if (hasAttemptedAutoConnect) return@collect
                when {
                    state is ConnectionState.Connected || state is ConnectionState.Connecting -> {
                        hasAttemptedAutoConnect = true
                    }
                    state is ConnectionState.Disconnected && state.isHidAppRegistered -> {
                        if (!lastAddress.isNullOrBlank()) {
                            val isBonded = hosts.any { it.address == lastAddress }
                            if (isBonded) {
                                hasAttemptedAutoConnect = true
                                hidController.connectToHost(lastAddress, isAutoConnect = true)
                            }
                        } else {
                            hasAttemptedAutoConnect = true
                        }
                    }
                }
            }
        }
    }

    // ==================== BLUETOOTH CONNECTION ====================

    fun requiredPermissions(): Array<String> = hidController.requiredPermissions()

    fun refreshBluetoothState() {
        hidController.refreshState()
    }

    fun connectToHost(address: String) {
        hasAttemptedAutoConnect = true
        hidController.connectToHost(address, isAutoConnect = false)
    }

    fun disconnectHost() {
        hasAttemptedAutoConnect = true
        hidController.disconnect()
    }

    fun startNearbyScan() {
        hidController.startNearbyScan()
    }

    fun stopNearbyScan() {
        hidController.stopNearbyScan()
    }

    fun pairWithHost(address: String) {
        hidController.pairWithHost(address)
    }

    fun reRegisterHidProfile() {
        hidController.reRegisterHidProfile()
    }

    // ==================== TOUCHPAD & MOUSE ====================

    fun onTouchpadMove(dxPx: Float, dyPx: Float) {
        val cfg = settings.value
        val speed = hypot(dxPx, dyPx)
        // Mild acceleration curve for fast flicks vs pixel-accurate slow drags
        val accel = (1f + (speed / 28f).coerceAtMost(1.35f))
        pointerAccumX += dxPx * cfg.pointerSensitivity * 0.45f * accel
        pointerAccumY += dyPx * cfg.pointerSensitivity * 0.45f * accel

        val sendX = pointerAccumX.toInt()
        val sendY = pointerAccumY.toInt()
        if (sendX != 0 || sendY != 0) {
            pointerAccumX -= sendX
            pointerAccumY -= sendY
            hidController.sendMouseReport(
                buttonsMask = _activeMouseButtons.value,
                totalDx = sendX,
                totalDy = sendY
            )
        }
    }

    fun onTouchpadScroll(dxPx: Float, dyPx: Float) {
        val cfg = settings.value
        val direction = if (cfg.naturalScrolling) -1f else 1f
        scrollAccumY += (dyPx / 26f) * cfg.scrollSensitivity * direction
        scrollAccumX += (-dxPx / 26f) * cfg.scrollSensitivity * direction

        val sendV = scrollAccumY.toInt()
        val sendH = scrollAccumX.toInt()
        if (sendV != 0 || sendH != 0) {
            scrollAccumY -= sendV
            scrollAccumX -= sendH
            hidController.sendMouseReport(
                buttonsMask = _activeMouseButtons.value,
                totalDx = 0,
                totalDy = 0,
                totalVWheel = sendV,
                totalHWheel = sendH
            )
        }
    }

    fun resetTouchpadAccumulators() {
        pointerAccumX = 0f
        pointerAccumY = 0f
        scrollAccumX = 0f
        scrollAccumY = 0f
    }

    fun setMouseButtonHeld(buttonBit: Int, pressed: Boolean) {
        val updated = if (pressed) {
            _activeMouseButtons.value or buttonBit
        } else {
            _activeMouseButtons.value and buttonBit.inv()
        }
        if (updated != _activeMouseButtons.value) {
            _activeMouseButtons.value = updated
            hidController.sendMouseReport(updated, 0, 0)
        }
    }

    fun clickMouseButton(buttonBit: Int) {
        viewModelScope.launch {
            val downMask = _activeMouseButtons.value or buttonBit
            _activeMouseButtons.value = downMask
            hidController.sendMouseReport(downMask, 0, 0)
            delay(28)
            val upMask = _activeMouseButtons.value and buttonBit.inv()
            _activeMouseButtons.value = upMask
            hidController.sendMouseReport(upMask, 0, 0)
        }
    }

    fun sendLeftClick() = clickMouseButton(HidConstants.MOUSE_BUTTON_LEFT)
    fun sendRightClick() = clickMouseButton(HidConstants.MOUSE_BUTTON_RIGHT)

    // ==================== KEYBOARD & MODIFIERS ====================

    fun toggleModifierTap(key: ModifierKey) {
        val current = _modifierStates.value
        val next = when (key) {
            ModifierKey.CTRL -> current.copy(ctrl = cycleTap(current.ctrl))
            ModifierKey.ALT -> current.copy(alt = cycleTap(current.alt))
            ModifierKey.SHIFT -> current.copy(shift = cycleTap(current.shift))
            ModifierKey.WIN -> current.copy(win = cycleTap(current.win))
        }
        _modifierStates.value = next
        hidController.sendKeyUp(next.toBitmask())
    }

    fun lockModifier(key: ModifierKey) {
        val current = _modifierStates.value
        val next = when (key) {
            ModifierKey.CTRL -> current.copy(ctrl = toggleLock(current.ctrl))
            ModifierKey.ALT -> current.copy(alt = toggleLock(current.alt))
            ModifierKey.SHIFT -> current.copy(shift = toggleLock(current.shift))
            ModifierKey.WIN -> current.copy(win = toggleLock(current.win))
        }
        _modifierStates.value = next
        hidController.sendKeyUp(next.toBitmask())
    }

    fun clearAllModifiers() {
        _modifierStates.value = ModifierStates()
        hidController.sendKeyUp(0)
    }

    fun toggleFnLayer() {
        _isFnActive.value = !_isFnActive.value
    }

    fun sendKey(keyCode: Int, extraModifierMask: Int = 0) {
        val mods = _modifierStates.value
        val combinedMask = mods.toBitmask() or extraModifierMask
        val nextMods = mods.clearLatched()
        _modifierStates.value = nextMods
        hidController.sendKeyTap(
            modifierMask = combinedMask,
            keyCode = keyCode,
            retainedModifierMask = nextMods.toBitmask()
        )
    }

    fun sendImeText(text: String) {
        hidController.sendTextString(text)
    }

    // ==================== MEDIA & MACROS ====================

    fun sendConsumerMedia(usageId: Int) {
        hidController.sendConsumerTap(usageId)
    }

    fun executeMacro(macro: MacroEntity) {
        if (macro.isConsumerMedia) {
            hidController.sendConsumerTap(macro.consumerUsage)
        } else {
            val retained = _modifierStates.value.retainedBitmask()
            hidController.sendKeyTap(
                modifierMask = macro.modifierMask,
                keyCode = macro.keyCode,
                retainedModifierMask = retained
            )
        }
    }

    fun saveMacro(macro: MacroEntity) {
        viewModelScope.launch {
            macroRepository.saveMacro(macro)
        }
    }

    fun toggleMacroPin(macro: MacroEntity) {
        viewModelScope.launch {
            macroRepository.togglePinned(macro)
        }
    }

    fun deleteMacro(id: Int) {
        viewModelScope.launch {
            macroRepository.deleteMacro(id)
        }
    }

    // ==================== SETTINGS ====================

    fun updatePointerSensitivity(value: Float) = viewModelScope.launch {
        settingsRepository.updatePointerSensitivity(value)
    }

    fun updateScrollSensitivity(value: Float) = viewModelScope.launch {
        settingsRepository.updateScrollSensitivity(value)
    }

    fun updateNaturalScrolling(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.updateNaturalScrolling(enabled)
    }

    fun updateTapToClick(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.updateTapToClick(enabled)
    }

    fun updateEdgeScrollBar(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.updateEdgeScrollBar(enabled)
    }

    fun updateHapticsEnabled(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.updateHapticsEnabled(enabled)
    }

    fun updateKeepScreenOn(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.updateKeepScreenOn(enabled)
    }

    fun updateThemeMode(mode: ThemeMode) = viewModelScope.launch {
        settingsRepository.updateThemeMode(mode)
    }

    fun updateDynamicColor(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.updateDynamicColor(enabled)
    }

    private fun cycleTap(mode: ModifierMode): ModifierMode = when (mode) {
        ModifierMode.OFF -> ModifierMode.LATCHED
        ModifierMode.LATCHED -> ModifierMode.LOCKED
        ModifierMode.LOCKED -> ModifierMode.OFF
    }

    private fun toggleLock(mode: ModifierMode): ModifierMode =
        if (mode == ModifierMode.LOCKED) ModifierMode.OFF else ModifierMode.LOCKED

    override fun onCleared() {
        super.onCleared()
        hidController.close()
    }
}
