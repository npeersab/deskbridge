package io.github.npeersab.deskbridge.ui.sheets

import android.bluetooth.BluetoothDevice
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothConnected
import androidx.compose.material.icons.automirrored.rounded.BluetoothSearching
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SettingsBluetooth
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import io.github.npeersab.deskbridge.R
import io.github.npeersab.deskbridge.hid.ConnectionState
import io.github.npeersab.deskbridge.hid.DiscoveredHost
import io.github.npeersab.deskbridge.hid.HidDiagnostics
import io.github.npeersab.deskbridge.hid.PairedHost

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BluetoothPairingSheet(
    connectionState: ConnectionState,
    pairedHosts: List<PairedHost>,
    discoveredHosts: List<DiscoveredHost>,
    diagnostics: HidDiagnostics,
    isDiscoverable: Boolean,
    onRequestPermissions: () -> Unit,
    onRequestEnableBluetooth: () -> Unit,
    onRequestDiscoverable: () -> Unit,
    onStartScan: () -> Unit,
    onStopScan: () -> Unit,
    onPairHost: (String) -> Unit,
    onConnectHost: (String) -> Unit,
    onDisconnect: () -> Unit,
    onReRegisterHid: () -> Unit,
    onRefresh: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    fun openSystemBluetoothSettings() {
        context.startActivity(
            Intent(Settings.ACTION_BLUETOOTH_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_pairing_hero),
                contentDescription = "Wireless Bluetooth pairing illustration",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp)
                    .clip(RoundedCornerShape(16.dp))
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "PC Bluetooth Pairing",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = "Zero PC software needed — connects as a native wireless keyboard & mouse.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier.testTag("refresh_bt_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Refresh paired devices"
                    )
                }
            }

            // Live HID Diagnostic Strip
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (diagnostics.isAppRegistered) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = if (diagnostics.isAppRegistered) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.tertiary
                                },
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (diagnostics.isAppRegistered) {
                                    "HID Keyboard & Mouse Ready"
                                } else if (diagnostics.hasProfileProxy) {
                                    "Registering HID Profile…"
                                } else {
                                    "Waiting for HID Service"
                                },
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                        TextButton(
                            onClick = onReRegisterHid,
                            modifier = Modifier.testTag("reregister_hid_button")
                        ) {
                            Text("Reset HID")
                        }
                    }
                    Text(
                        text = "Status: ${diagnostics.lastEvent}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            when (connectionState) {
                ConnectionState.UnsupportedOs -> {
                    StatusAlertCard(
                        title = "Android 9+ Required",
                        body = "Native Bluetooth HID Device mode requires Android 9.0 (API 28) or newer.",
                        isError = true
                    )
                }
                ConnectionState.BluetoothUnavailable -> {
                    StatusAlertCard(
                        title = "Bluetooth Hardware Unavailable",
                        body = "No Bluetooth adapter was detected on this device or emulator. Controls can still be previewed and macros customized locally.",
                        isError = true
                    )
                }
                ConnectionState.PermissionsRequired -> {
                    StatusAlertCard(
                        title = "Nearby Devices Permission Needed",
                        body = "Allow Nearby Devices access so DeskBridge can register as a Bluetooth keyboard/mouse and connect to your PC.",
                        isError = false,
                        actionLabel = "Grant Permission",
                        onAction = onRequestPermissions
                    )
                }
                ConnectionState.BluetoothDisabled -> {
                    StatusAlertCard(
                        title = "Bluetooth is Turned Off",
                        body = "Turn on Bluetooth to connect to a paired Windows, Linux, or macOS PC.",
                        isError = false,
                        actionLabel = "Enable Bluetooth",
                        onAction = onRequestEnableBluetooth
                    )
                }
                is ConnectionState.Error -> {
                    StatusAlertCard(
                        title = "Connection Issue",
                        body = connectionState.message,
                        isError = true,
                        actionLabel = if (connectionState.isStalePairingSuspected) "Open Bluetooth Settings" else "Retry Refresh",
                        onAction = if (connectionState.isStalePairingSuspected) ::openSystemBluetoothSettings else onRefresh
                    )
                }
                is ConnectionState.Connected -> {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.BluetoothConnected,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Connected to ${connectionState.host.name}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = connectionState.host.address,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                    )
                                }
                            }
                            FilledTonalButton(
                                onClick = onDisconnect,
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                ),
                                modifier = Modifier.testTag("disconnect_pc_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LinkOff,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Disconnect")
                            }
                        }
                    }
                }
                is ConnectionState.Connecting -> {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.5.dp
                            )
                            Column {
                                Text(
                                    text = "Connecting to ${connectionState.host.name}…",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = "Waiting for PC to accept Bluetooth HID keyboard/mouse link.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                }
                is ConnectionState.Disconnected -> {
                    // Ready
                }
            }

            if (connectionState !is ConnectionState.BluetoothUnavailable &&
                connectionState !is ConnectionState.UnsupportedOs
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Pair a PC (Important if Previously Paired)",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "Keep DeskBridge open while pairing! If this phone was previously paired to your PC for file sharing or Phone Link, remove/forget the old pairing on both devices first so Windows detects DeskBridge as a Keyboard & Mouse.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = onRequestDiscoverable,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("make_discoverable_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.BluetoothSearching,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isDiscoverable) "Visible" else "Discoverable")
                            }
                            FilledTonalButton(
                                onClick = { if (diagnostics.isScanning) onStopScan() else onStartScan() },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("scan_nearby_pcs_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Radar,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (diagnostics.isScanning) "Stop Scan" else "Scan PCs")
                            }
                            OutlinedButton(
                                onClick = ::openSystemBluetoothSettings,
                                modifier = Modifier.testTag("open_bt_settings_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SettingsBluetooth,
                                    contentDescription = "System Bluetooth settings",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                if (diagnostics.isScanning || discoveredHosts.isNotEmpty()) {
                    Text(
                        text = "Nearby Discovered Devices (${discoveredHosts.size})",
                        style = MaterialTheme.typography.titleSmall
                    )
                    if (discoveredHosts.isEmpty()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(vertical = 6.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Text(
                                text = "Looking for discoverable PCs nearby…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            discoveredHosts.forEach { host ->
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceContainer,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                imageVector = if (host.isComputer) Icons.Rounded.Computer else Icons.Rounded.Devices,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column {
                                                Text(text = host.name, style = MaterialTheme.typography.titleSmall)
                                                Text(
                                                    text = host.address,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        FilledTonalButton(onClick = { onPairHost(host.address) }) {
                                            Text(if (host.bondState == BluetoothDevice.BOND_BONDED) "Connect" else "Pair")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Text(
                    text = "Paired Devices (${pairedHosts.size})",
                    style = MaterialTheme.typography.titleSmall
                )

                if (pairedHosts.isEmpty()) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bluetooth,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "No paired PCs found yet. Tap Discoverable or Scan PCs above.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        pairedHosts.forEach { host ->
                            val isConnected = (connectionState as? ConnectionState.Connected)?.host?.address == host.address
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = if (host.isComputer) Icons.Rounded.Computer else Icons.Rounded.Devices,
                                            contentDescription = null,
                                            tint = if (isConnected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = host.name,
                                                style = MaterialTheme.typography.titleSmall
                                            )
                                            Text(
                                                text = host.address,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    if (isConnected) {
                                        OutlinedButton(onClick = onDisconnect) {
                                            Text("Disconnect")
                                        }
                                    } else {
                                        FilledTonalButton(
                                            onClick = { onConnectHost(host.address) },
                                            modifier = Modifier.testTag("connect_host_${host.address}")
                                        ) {
                                            Text("Connect")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusAlertCard(
    title: String,
    body: String,
    isError: Boolean,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isError) {
                MaterialTheme.colorScheme.errorContainer
            } else {
                MaterialTheme.colorScheme.secondaryContainer
            }
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.WarningAmber,
                    contentDescription = null,
                    tint = if (isError) {
                        MaterialTheme.colorScheme.onErrorContainer
                    } else {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    }
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (isError) {
                        MaterialTheme.colorScheme.onErrorContainer
                    } else {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    }
                )
            }
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isError) {
                    MaterialTheme.colorScheme.onErrorContainer
                } else {
                    MaterialTheme.colorScheme.onSecondaryContainer
                }
            )
            if (actionLabel != null && onAction != null) {
                Button(
                    onClick = onAction,
                    modifier = Modifier.testTag("bt_alert_action_button")
                ) {
                    Text(actionLabel)
                }
            }
        }
    }
}
