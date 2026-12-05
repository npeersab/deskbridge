package io.github.npeersab.deskbridge.ui

import android.bluetooth.BluetoothAdapter
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.npeersab.deskbridge.data.MacroEntity
import io.github.npeersab.deskbridge.hid.HidConstants
import io.github.npeersab.deskbridge.ui.components.TopConnectionBar
import io.github.npeersab.deskbridge.ui.screens.KeyboardScreen
import io.github.npeersab.deskbridge.ui.screens.MediaMacrosScreen
import io.github.npeersab.deskbridge.ui.screens.TouchpadScreen
import io.github.npeersab.deskbridge.ui.sheets.BluetoothPairingSheet
import io.github.npeersab.deskbridge.ui.sheets.MacroEditorSheet
import io.github.npeersab.deskbridge.ui.sheets.SettingsSheet
import kotlinx.coroutines.launch

enum class RemoteTab(val label: String) {
    TOUCHPAD("Touchpad"),
    KEYBOARD("Keyboard"),
    MACROS("Media & Macros")
}

@Composable
fun DeskBridgeApp(
    viewModel: DeskBridgeViewModel
) {
    val connectionState by viewModel.connectionState.collectAsStateWithLifecycle()
    val pairedHosts by viewModel.pairedHosts.collectAsStateWithLifecycle()
    val discoveredHosts by viewModel.discoveredHosts.collectAsStateWithLifecycle()
    val hostLedState by viewModel.hostLedState.collectAsStateWithLifecycle()
    val isDiscoverable by viewModel.isDiscoverable.collectAsStateWithLifecycle()
    val diagnostics by viewModel.diagnostics.collectAsStateWithLifecycle()
    val macros by viewModel.macros.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val modifierStates by viewModel.modifierStates.collectAsStateWithLifecycle()
    val isFnActive by viewModel.isFnActive.collectAsStateWithLifecycle()
    val activeMouseButtons by viewModel.activeMouseButtons.collectAsStateWithLifecycle()
    val lastPacketLabel by viewModel.lastPacketLabel.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(RemoteTab.TOUCHPAD) }
    var showBluetoothSheet by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var editingMacro by remember { mutableStateOf<MacroEntity?>(null) }
    var showMacroEditor by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        viewModel.refreshBluetoothState()
        val allGranted = results.values.all { it }
        if (!allGranted) {
            coroutineScope.launch {
                snackbarHostState.showSnackbar("Nearby Devices permission is needed to connect to your PC.")
            }
        }
    }

    val btEnableLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.refreshBluetoothState()
    }

    val discoverableLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.refreshBluetoothState()
    }

    BackHandler(enabled = currentTab != RemoteTab.TOUCHPAD) {
        currentTab = RemoteTab.TOUCHPAD
    }

    val pinnedMacros = remember(macros) {
        macros.filter { it.isPinned }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                TopConnectionBar(
                    connectionState = connectionState,
                    hostLedState = hostLedState,
                    lastPacketLabel = lastPacketLabel,
                    onOpenBluetoothSheet = {
                        viewModel.refreshBluetoothState()
                        showBluetoothSheet = true
                    },
                    onOpenSettings = { showSettingsSheet = true }
                )
            },
            bottomBar = {
                if (!isExpanded) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        RemoteTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isExpanded) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        RemoteTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    Text(if (tab == RemoteTab.TOUCHPAD) "Desk Split" else tab.label)
                                },
                                modifier = Modifier.testTag("rail_${tab.name.lowercase()}")
                            )
                        }
                    }
                    VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when {
                        isExpanded && currentTab == RemoteTab.TOUCHPAD -> {
                            // Tablet / Landscape Split Desk View: Touchpad + Keyboard side-by-side
                            Row(modifier = Modifier.fillMaxSize()) {
                                TouchpadScreen(
                                    connectionState = connectionState,
                                    settings = settings,
                                    pinnedMacros = pinnedMacros,
                                    activeMouseButtons = activeMouseButtons,
                                    onMove = viewModel::onTouchpadMove,
                                    onScroll = viewModel::onTouchpadScroll,
                                    onResetAccumulators = viewModel::resetTouchpadAccumulators,
                                    onLeftClick = viewModel::sendLeftClick,
                                    onRightClick = viewModel::sendRightClick,
                                    onMiddleClick = { viewModel.clickMouseButton(HidConstants.MOUSE_BUTTON_MIDDLE) },
                                    onButtonHeld = viewModel::setMouseButtonHeld,
                                    onExecuteMacro = viewModel::executeMacro,
                                    onOpenBluetoothSheet = { showBluetoothSheet = true },
                                    modifier = Modifier.weight(1.05f)
                                )
                                VerticalDivider(
                                    modifier = Modifier.fillMaxHeight(),
                                    color = MaterialTheme.colorScheme.outlineVariant
                                )
                                KeyboardScreen(
                                    modifierStates = modifierStates,
                                    isFnActive = isFnActive,
                                    hostLedState = hostLedState,
                                    settings = settings,
                                    onToggleModifierTap = viewModel::toggleModifierTap,
                                    onLockModifier = viewModel::lockModifier,
                                    onClearModifiers = viewModel::clearAllModifiers,
                                    onToggleFn = viewModel::toggleFnLayer,
                                    onSendKey = viewModel::sendKey,
                                    onSendImeText = viewModel::sendImeText,
                                    compactMode = true,
                                    modifier = Modifier.weight(1.1f)
                                )
                            }
                        }
                        currentTab == RemoteTab.TOUCHPAD -> {
                            TouchpadScreen(
                                connectionState = connectionState,
                                settings = settings,
                                pinnedMacros = pinnedMacros,
                                activeMouseButtons = activeMouseButtons,
                                onMove = viewModel::onTouchpadMove,
                                onScroll = viewModel::onTouchpadScroll,
                                onResetAccumulators = viewModel::resetTouchpadAccumulators,
                                onLeftClick = viewModel::sendLeftClick,
                                onRightClick = viewModel::sendRightClick,
                                onMiddleClick = { viewModel.clickMouseButton(HidConstants.MOUSE_BUTTON_MIDDLE) },
                                onButtonHeld = viewModel::setMouseButtonHeld,
                                onExecuteMacro = viewModel::executeMacro,
                                onOpenBluetoothSheet = { showBluetoothSheet = true }
                            )
                        }
                        currentTab == RemoteTab.KEYBOARD -> {
                            KeyboardScreen(
                                modifierStates = modifierStates,
                                isFnActive = isFnActive,
                                hostLedState = hostLedState,
                                settings = settings,
                                onToggleModifierTap = viewModel::toggleModifierTap,
                                onLockModifier = viewModel::lockModifier,
                                onClearModifiers = viewModel::clearAllModifiers,
                                onToggleFn = viewModel::toggleFnLayer,
                                onSendKey = viewModel::sendKey,
                                onSendImeText = viewModel::sendImeText
                            )
                        }
                        currentTab == RemoteTab.MACROS -> {
                            MediaMacrosScreen(
                                macros = macros,
                                settings = settings,
                                onSendConsumerMedia = viewModel::sendConsumerMedia,
                                onExecuteMacro = viewModel::executeMacro,
                                onTogglePin = viewModel::toggleMacroPin,
                                onCreateMacro = {
                                    editingMacro = null
                                    showMacroEditor = true
                                },
                                onEditMacro = { macro ->
                                    editingMacro = macro
                                    showMacroEditor = true
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showBluetoothSheet) {
        BluetoothPairingSheet(
            connectionState = connectionState,
            pairedHosts = pairedHosts,
            discoveredHosts = discoveredHosts,
            diagnostics = diagnostics,
            isDiscoverable = isDiscoverable,
            onRequestPermissions = {
                permissionLauncher.launch(viewModel.requiredPermissions())
            },
            onRequestEnableBluetooth = {
                btEnableLauncher.launch(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE))
            },
            onRequestDiscoverable = {
                val intent = Intent(BluetoothAdapter.ACTION_REQUEST_DISCOVERABLE).apply {
                    putExtra(BluetoothAdapter.EXTRA_DISCOVERABLE_DURATION, 120)
                }
                discoverableLauncher.launch(intent)
            },
            onStartScan = viewModel::startNearbyScan,
            onStopScan = viewModel::stopNearbyScan,
            onPairHost = viewModel::pairWithHost,
            onConnectHost = viewModel::connectToHost,
            onDisconnect = viewModel::disconnectHost,
            onReRegisterHid = viewModel::reRegisterHidProfile,
            onRefresh = viewModel::refreshBluetoothState,
            onDismiss = {
                viewModel.stopNearbyScan()
                showBluetoothSheet = false
            }
        )
    }

    if (showSettingsSheet) {
        SettingsSheet(
            settings = settings,
            onPointerSensitivityChange = viewModel::updatePointerSensitivity,
            onScrollSensitivityChange = viewModel::updateScrollSensitivity,
            onNaturalScrollingChange = viewModel::updateNaturalScrolling,
            onTapToClickChange = viewModel::updateTapToClick,
            onEdgeScrollBarChange = viewModel::updateEdgeScrollBar,
            onHapticsEnabledChange = viewModel::updateHapticsEnabled,
            onKeepScreenOnChange = viewModel::updateKeepScreenOn,
            onThemeModeChange = viewModel::updateThemeMode,
            onDynamicColorChange = viewModel::updateDynamicColor,
            onDismiss = { showSettingsSheet = false }
        )
    }

    if (showMacroEditor) {
        MacroEditorSheet(
            initialMacro = editingMacro,
            onSave = viewModel::saveMacro,
            onDelete = viewModel::deleteMacro,
            onDismiss = { showMacroEditor = false }
        )
    }
}

private fun tabIcon(tab: RemoteTab, selected: Boolean) = when (tab) {
    RemoteTab.TOUCHPAD -> if (selected) Icons.Rounded.TouchApp else Icons.Outlined.TouchApp
    RemoteTab.KEYBOARD -> if (selected) Icons.Rounded.Keyboard else Icons.Outlined.Keyboard
    RemoteTab.MACROS -> if (selected) Icons.Rounded.GridView else Icons.Outlined.GridView
}
