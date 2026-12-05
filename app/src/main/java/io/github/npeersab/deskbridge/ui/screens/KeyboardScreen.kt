package io.github.npeersab.deskbridge.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.KeyboardReturn
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.KeyboardCapslock
import androidx.compose.material.icons.rounded.SpaceBar
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.npeersab.deskbridge.data.ControlSettings
import io.github.npeersab.deskbridge.hid.HidKeyCodes
import io.github.npeersab.deskbridge.hid.HostLedState
import io.github.npeersab.deskbridge.ui.ModifierKey
import io.github.npeersab.deskbridge.ui.ModifierMode
import io.github.npeersab.deskbridge.ui.ModifierStates

private data class KeySpec(
    val label: String,
    val fnLabel: String? = null,
    val code: Int,
    val fnCode: Int? = null,
    val weight: Float = 1f,
    val icon: ImageVector? = null
)

@Composable
fun KeyboardScreen(
    modifierStates: ModifierStates,
    isFnActive: Boolean,
    hostLedState: HostLedState,
    settings: ControlSettings,
    onToggleModifierTap: (ModifierKey) -> Unit,
    onLockModifier: (ModifierKey) -> Unit,
    onClearModifiers: () -> Unit,
    onToggleFn: () -> Unit,
    onSendKey: (Int, Int) -> Unit,
    onSendImeText: (String) -> Unit,
    modifier: Modifier = Modifier,
    compactMode: Boolean = false
) {
    val haptics = LocalHapticFeedback.current
    var imeText by remember { mutableStateOf("") }
    var showImeBridge by remember { mutableStateOf(false) }

    fun triggerHaptic() {
        if (settings.hapticsEnabled) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    val numberRow = remember {
        listOf(
            KeySpec("1", "F1", HidKeyCodes.KEY_1, HidKeyCodes.KEY_F1),
            KeySpec("2", "F2", HidKeyCodes.KEY_2, HidKeyCodes.KEY_F2),
            KeySpec("3", "F3", HidKeyCodes.KEY_3, HidKeyCodes.KEY_F3),
            KeySpec("4", "F4", HidKeyCodes.KEY_4, HidKeyCodes.KEY_F4),
            KeySpec("5", "F5", HidKeyCodes.KEY_5, HidKeyCodes.KEY_F5),
            KeySpec("6", "F6", HidKeyCodes.KEY_6, HidKeyCodes.KEY_F6),
            KeySpec("7", "F7", HidKeyCodes.KEY_7, HidKeyCodes.KEY_F7),
            KeySpec("8", "F8", HidKeyCodes.KEY_8, HidKeyCodes.KEY_F8),
            KeySpec("9", "F9", HidKeyCodes.KEY_9, HidKeyCodes.KEY_F9),
            KeySpec("0", "F10", HidKeyCodes.KEY_0, HidKeyCodes.KEY_F10),
            KeySpec("-", "F11", HidKeyCodes.KEY_MINUS, HidKeyCodes.KEY_F11),
            KeySpec("=", "F12", HidKeyCodes.KEY_EQUAL, HidKeyCodes.KEY_F12)
        )
    }

    val rowQ = remember {
        listOf(
            KeySpec("Q", null, HidKeyCodes.KEY_Q),
            KeySpec("W", null, HidKeyCodes.KEY_W),
            KeySpec("E", null, HidKeyCodes.KEY_E),
            KeySpec("R", null, HidKeyCodes.KEY_R),
            KeySpec("T", null, HidKeyCodes.KEY_T),
            KeySpec("Y", null, HidKeyCodes.KEY_Y),
            KeySpec("U", null, HidKeyCodes.KEY_U),
            KeySpec("I", null, HidKeyCodes.KEY_I),
            KeySpec("O", null, HidKeyCodes.KEY_O),
            KeySpec("P", null, HidKeyCodes.KEY_P)
        )
    }

    val rowA = remember {
        listOf(
            KeySpec("A", null, HidKeyCodes.KEY_A),
            KeySpec("S", null, HidKeyCodes.KEY_S),
            KeySpec("D", null, HidKeyCodes.KEY_D),
            KeySpec("F", null, HidKeyCodes.KEY_F),
            KeySpec("G", null, HidKeyCodes.KEY_G),
            KeySpec("H", null, HidKeyCodes.KEY_H),
            KeySpec("J", null, HidKeyCodes.KEY_J),
            KeySpec("K", null, HidKeyCodes.KEY_K),
            KeySpec("L", null, HidKeyCodes.KEY_L),
            KeySpec(";", ":", HidKeyCodes.KEY_SEMICOLON)
        )
    }

    val rowZ = remember {
        listOf(
            KeySpec("Z", null, HidKeyCodes.KEY_Z),
            KeySpec("X", null, HidKeyCodes.KEY_X),
            KeySpec("C", null, HidKeyCodes.KEY_C),
            KeySpec("V", null, HidKeyCodes.KEY_V),
            KeySpec("B", null, HidKeyCodes.KEY_B),
            KeySpec("N", null, HidKeyCodes.KEY_N),
            KeySpec("M", null, HidKeyCodes.KEY_M),
            KeySpec(",", "<", HidKeyCodes.KEY_COMMA),
            KeySpec(".", ">", HidKeyCodes.KEY_DOT),
            KeySpec("/", "?", HidKeyCodes.KEY_SLASH)
        )
    }

    val shiftActive = modifierStates.shift != ModifierMode.OFF

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.Bottom)
    ) {
        // Modifier & Utility Strip
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
            contentPadding = PaddingValues(horizontal = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            item {
                ModifierChip(
                    label = "Ctrl",
                    mode = modifierStates.ctrl,
                    onTap = {
                        triggerHaptic()
                        onToggleModifierTap(ModifierKey.CTRL)
                    },
                    onLongPress = {
                        triggerHaptic()
                        onLockModifier(ModifierKey.CTRL)
                    },
                    testTag = "mod_ctrl_chip"
                )
            }
            item {
                ModifierChip(
                    label = "Alt",
                    mode = modifierStates.alt,
                    onTap = {
                        triggerHaptic()
                        onToggleModifierTap(ModifierKey.ALT)
                    },
                    onLongPress = {
                        triggerHaptic()
                        onLockModifier(ModifierKey.ALT)
                    },
                    testTag = "mod_alt_chip"
                )
            }
            item {
                ModifierChip(
                    label = "Shift",
                    mode = modifierStates.shift,
                    onTap = {
                        triggerHaptic()
                        onToggleModifierTap(ModifierKey.SHIFT)
                    },
                    onLongPress = {
                        triggerHaptic()
                        onLockModifier(ModifierKey.SHIFT)
                    },
                    testTag = "mod_shift_chip"
                )
            }
            item {
                ModifierChip(
                    label = "Win",
                    mode = modifierStates.win,
                    onTap = {
                        triggerHaptic()
                        onToggleModifierTap(ModifierKey.WIN)
                    },
                    onLongPress = {
                        triggerHaptic()
                        onLockModifier(ModifierKey.WIN)
                    },
                    testTag = "mod_win_chip"
                )
            }
            item {
                StripToggleChip(
                    label = "Fn",
                    selected = isFnActive,
                    onClick = {
                        triggerHaptic()
                        onToggleFn()
                    },
                    testTag = "fn_toggle_chip"
                )
            }
            item {
                StripToggleChip(
                    label = "Phone IME",
                    selected = showImeBridge,
                    onClick = { showImeBridge = !showImeBridge },
                    testTag = "ime_bridge_toggle"
                )
            }
            if (modifierStates.toBitmask() != 0) {
                item {
                    StripToggleChip(
                        label = "Clear",
                        selected = true,
                        isDestructive = true,
                        onClick = onClearModifiers,
                        testTag = "clear_mods_chip"
                    )
                }
            }
        }

        AnimatedVisibility(visible = showImeBridge) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = imeText,
                    onValueChange = { imeText = it },
                    placeholder = { Text("Type or dictate text to send to PC…") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (imeText.isNotEmpty()) {
                                onSendImeText(imeText)
                                imeText = ""
                            }
                        }
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ime_bridge_input")
                )
                FilledIconButton(
                    onClick = {
                        if (imeText.isNotEmpty()) {
                            triggerHaptic()
                            onSendImeText(imeText)
                            imeText = ""
                        }
                    },
                    modifier = Modifier.testTag("ime_bridge_send_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Send text to PC"
                    )
                }
            }
        }

        // Top Navigation & Special Key Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            val topUtility = listOf(
                KeySpec("Esc", null, HidKeyCodes.KEY_ESC, weight = 1f),
                KeySpec("Tab", null, HidKeyCodes.KEY_TAB, weight = 1f),
                KeySpec("Caps", null, HidKeyCodes.KEY_CAPS_LOCK, weight = 1.1f, icon = Icons.Rounded.KeyboardCapslock),
                KeySpec("Home", "PgUp", HidKeyCodes.KEY_HOME, HidKeyCodes.KEY_PAGE_UP, weight = 1f),
                KeySpec("End", "PgDn", HidKeyCodes.KEY_END, HidKeyCodes.KEY_PAGE_DOWN, weight = 1f),
                KeySpec("PrtSc", null, HidKeyCodes.KEY_PRINT_SCREEN, weight = 1f),
                KeySpec("Del", "Ins", HidKeyCodes.KEY_DELETE, HidKeyCodes.KEY_INSERT, weight = 1f)
            )
            topUtility.forEach { spec ->
                val isCapsHighlighted = spec.code == HidKeyCodes.KEY_CAPS_LOCK && hostLedState.capsLock
                KeycapButton(
                    label = if (isFnActive && spec.fnLabel != null) spec.fnLabel else spec.label,
                    icon = spec.icon,
                    highlighted = isCapsHighlighted,
                    heightDp = if (compactMode) 38 else 42,
                    onClick = {
                        triggerHaptic()
                        val code = if (isFnActive && spec.fnCode != null) spec.fnCode else spec.code
                        onSendKey(code, 0)
                    },
                    modifier = Modifier.weight(spec.weight)
                )
            }
        }

        // Row 1: Numbers / F1-F12
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            numberRow.forEach { spec ->
                val display = if (isFnActive && spec.fnLabel != null) spec.fnLabel else spec.label
                val code = if (isFnActive && spec.fnCode != null) spec.fnCode else spec.code
                KeycapButton(
                    label = display,
                    highlighted = isFnActive,
                    heightDp = if (compactMode) 42 else 46,
                    onClick = {
                        triggerHaptic()
                        onSendKey(code, 0)
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Row 2: Q - P + Brackets
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            rowQ.forEach { spec ->
                KeycapButton(
                    label = if (shiftActive) spec.label.uppercase() else spec.label.lowercase(),
                    heightDp = if (compactMode) 44 else 50,
                    onClick = {
                        triggerHaptic()
                        onSendKey(spec.code, 0)
                    },
                    modifier = Modifier.weight(1f)
                )
            }
            KeycapButton(
                label = "[",
                heightDp = if (compactMode) 44 else 50,
                onClick = {
                    triggerHaptic()
                    onSendKey(HidKeyCodes.KEY_LEFT_BRACE, 0)
                },
                modifier = Modifier.weight(0.85f)
            )
            KeycapButton(
                label = "]",
                heightDp = if (compactMode) 44 else 50,
                onClick = {
                    triggerHaptic()
                    onSendKey(HidKeyCodes.KEY_RIGHT_BRACE, 0)
                },
                modifier = Modifier.weight(0.85f)
            )
        }

        // Row 3: A - L + ; + '
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            rowA.forEach { spec ->
                val label = if (spec.code == HidKeyCodes.KEY_SEMICOLON) {
                    if (shiftActive) ":" else ";"
                } else {
                    if (shiftActive) spec.label.uppercase() else spec.label.lowercase()
                }
                KeycapButton(
                    label = label,
                    heightDp = if (compactMode) 44 else 50,
                    onClick = {
                        triggerHaptic()
                        onSendKey(spec.code, 0)
                    },
                    modifier = Modifier.weight(1f)
                )
            }
            KeycapButton(
                label = if (shiftActive) "\"" else "'",
                heightDp = if (compactMode) 44 else 50,
                onClick = {
                    triggerHaptic()
                    onSendKey(HidKeyCodes.KEY_APOSTROPHE, 0)
                },
                modifier = Modifier.weight(1f)
            )
        }

        // Row 4: Z - / + Backspace
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            rowZ.forEach { spec ->
                val label = when {
                    spec.fnLabel != null && shiftActive -> spec.fnLabel
                    spec.fnLabel != null -> spec.label
                    shiftActive -> spec.label.uppercase()
                    else -> spec.label.lowercase()
                }
                KeycapButton(
                    label = label,
                    heightDp = if (compactMode) 44 else 50,
                    onClick = {
                        triggerHaptic()
                        onSendKey(spec.code, 0)
                    },
                    modifier = Modifier.weight(1f)
                )
            }
            KeycapButton(
                label = "Bksp",
                icon = Icons.AutoMirrored.Rounded.Backspace,
                highlighted = false,
                isActionKey = true,
                heightDp = if (compactMode) 44 else 50,
                onClick = {
                    triggerHaptic()
                    onSendKey(HidKeyCodes.KEY_BACKSPACE, 0)
                },
                modifier = Modifier
                    .weight(1.5f)
                    .testTag("key_backspace")
            )
        }

        // Row 5: Space, Arrow Cluster, Enter
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            KeycapButton(
                label = "\\",
                heightDp = if (compactMode) 44 else 50,
                onClick = {
                    triggerHaptic()
                    onSendKey(HidKeyCodes.KEY_BACKSLASH, 0)
                },
                modifier = Modifier.weight(0.9f)
            )
            KeycapButton(
                label = "Space",
                icon = Icons.Rounded.SpaceBar,
                heightDp = if (compactMode) 44 else 50,
                onClick = {
                    triggerHaptic()
                    onSendKey(HidKeyCodes.KEY_SPACE, 0)
                },
                modifier = Modifier
                    .weight(3.2f)
                    .testTag("key_space")
            )
            KeycapButton(
                label = "Left",
                icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                heightDp = if (compactMode) 44 else 50,
                onClick = {
                    triggerHaptic()
                    onSendKey(HidKeyCodes.KEY_LEFT, 0)
                },
                modifier = Modifier.weight(1f)
            )
            KeycapButton(
                label = "Up",
                icon = Icons.Rounded.KeyboardArrowUp,
                heightDp = if (compactMode) 44 else 50,
                onClick = {
                    triggerHaptic()
                    onSendKey(HidKeyCodes.KEY_UP, 0)
                },
                modifier = Modifier.weight(1f)
            )
            KeycapButton(
                label = "Down",
                icon = Icons.Rounded.KeyboardArrowDown,
                heightDp = if (compactMode) 44 else 50,
                onClick = {
                    triggerHaptic()
                    onSendKey(HidKeyCodes.KEY_DOWN, 0)
                },
                modifier = Modifier.weight(1f)
            )
            KeycapButton(
                label = "Right",
                icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                heightDp = if (compactMode) 44 else 50,
                onClick = {
                    triggerHaptic()
                    onSendKey(HidKeyCodes.KEY_RIGHT, 0)
                },
                modifier = Modifier.weight(1f)
            )
            KeycapButton(
                label = "Enter",
                icon = Icons.AutoMirrored.Rounded.KeyboardReturn,
                isActionKey = true,
                heightDp = if (compactMode) 44 else 50,
                onClick = {
                    triggerHaptic()
                    onSendKey(HidKeyCodes.KEY_ENTER, 0)
                },
                modifier = Modifier
                    .weight(1.5f)
                    .testTag("key_enter")
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ModifierChip(
    label: String,
    mode: ModifierMode,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
    testTag: String
) {
    val containerColor = when (mode) {
        ModifierMode.OFF -> MaterialTheme.colorScheme.surfaceContainerHigh
        ModifierMode.LATCHED -> MaterialTheme.colorScheme.tertiaryContainer
        ModifierMode.LOCKED -> MaterialTheme.colorScheme.primary
    }
    val contentColor = when (mode) {
        ModifierMode.OFF -> MaterialTheme.colorScheme.onSurface
        ModifierMode.LATCHED -> MaterialTheme.colorScheme.onTertiaryContainer
        ModifierMode.LOCKED -> MaterialTheme.colorScheme.onPrimary
    }

    Surface(
        color = containerColor,
        shape = RoundedCornerShape(10.dp),
        tonalElevation = if (mode == ModifierMode.OFF) 1.dp else 3.dp,
        modifier = Modifier
            .height(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .combinedClickable(
                onClick = onTap,
                onLongClick = onLongPress
            )
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor
            )
            if (mode == ModifierMode.LOCKED) {
                Text(
                    text = "LOCK",
                    style = MaterialTheme.typography.labelSmall,
                    color = contentColor.copy(alpha = 0.9f)
                )
            }
        }
    }
}

@Composable
private fun StripToggleChip(
    label: String,
    selected: Boolean,
    isDestructive: Boolean = false,
    onClick: () -> Unit,
    testTag: String
) {
    val containerColor = when {
        isDestructive -> MaterialTheme.colorScheme.errorContainer
        selected -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surfaceContainerLow
    }
    val contentColor = when {
        isDestructive -> MaterialTheme.colorScheme.onErrorContainer
        selected -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val border = if (!selected && !isDestructive) {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    } else {
        null
    }

    Surface(
        color = containerColor,
        shape = RoundedCornerShape(10.dp),
        border = border,
        tonalElevation = if (selected) 3.dp else 0.dp,
        onClick = onClick,
        modifier = Modifier
            .height(38.dp)
            .testTag(testTag)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 12.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor
            )
        }
    }
}

@Composable
private fun KeycapButton(
    label: String,
    icon: ImageVector? = null,
    highlighted: Boolean = false,
    isActionKey: Boolean = false,
    heightDp: Int = 48,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = when {
        highlighted -> MaterialTheme.colorScheme.tertiaryContainer
        isActionKey -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val fgColor = when {
        highlighted -> MaterialTheme.colorScheme.onTertiaryContainer
        isActionKey -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurface
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(10.dp),
        tonalElevation = 1.dp,
        shadowElevation = 1.dp,
        onClick = onClick,
        modifier = modifier.height(heightDp.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 2.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = fgColor,
                    modifier = Modifier.size(18.dp)
                )
            } else {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = if (label.length > 2) 11.sp else 14.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Clip,
                    color = fgColor
                )
            }
        }
    }
}
