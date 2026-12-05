package io.github.npeersab.deskbridge.ui.sheets

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import io.github.npeersab.deskbridge.data.MacroCategory
import io.github.npeersab.deskbridge.data.MacroEntity
import io.github.npeersab.deskbridge.hid.HidKeyCodes
import io.github.npeersab.deskbridge.ui.components.MacroIconMapper

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MacroEditorSheet(
    initialMacro: MacroEntity?,
    onSave: (MacroEntity) -> Unit,
    onDelete: ((Int) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var label by remember(initialMacro) { mutableStateOf(initialMacro?.label.orEmpty()) }
    var category by remember(initialMacro) {
        mutableStateOf(initialMacro?.category ?: MacroCategory.CUSTOM.name)
    }
    var isConsumerMedia by remember(initialMacro) {
        mutableStateOf(initialMacro?.isConsumerMedia ?: false)
    }
    var modifierMask by remember(initialMacro) {
        mutableIntStateOf(initialMacro?.modifierMask ?: HidKeyCodes.MOD_LEFT_CTRL)
    }
    var keyCode by remember(initialMacro) {
        mutableIntStateOf(initialMacro?.keyCode?.takeIf { it != 0 } ?: HidKeyCodes.KEY_C)
    }
    var consumerUsage by remember(initialMacro) {
        mutableIntStateOf(initialMacro?.consumerUsage?.takeIf { it != 0 } ?: HidKeyCodes.CONSUMER_PLAY_PAUSE)
    }
    var iconKey by remember(initialMacro) {
        mutableStateOf(initialMacro?.iconKey ?: "bolt")
    }
    var isPinned by remember(initialMacro) {
        mutableStateOf(initialMacro?.isPinned ?: true)
    }

    var keyDropdownExpanded by remember { mutableStateOf(false) }

    val selectedKeyLabel = if (isConsumerMedia) {
        HidKeyCodes.selectableConsumerKeys.firstOrNull { it.code == consumerUsage }?.label ?: "Select Media Action"
    } else {
        HidKeyCodes.selectableKeys.firstOrNull { it.code == keyCode }?.label ?: "Select Key"
    }

    val previewBadge = HidKeyCodes.formatShortcutBadge(
        modifierMask = modifierMask,
        keyCode = keyCode,
        isConsumerMedia = isConsumerMedia,
        consumerUsage = consumerUsage
    )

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (initialMacro == null) "Create Shortcut Macro" else "Edit Shortcut Macro",
                    style = MaterialTheme.typography.headlineSmall
                )
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = previewBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            OutlinedTextField(
                value = label,
                onValueChange = { if (it.length <= 28) label = it },
                label = { Text("Button Label") },
                placeholder = { Text("e.g., Terminal, Mute Mic, Refresh") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("macro_label_input")
            )

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = !isConsumerMedia,
                    onClick = { isConsumerMedia = false },
                    shape = SegmentedButtonDefaults.itemShape(0, 2)
                ) {
                    Text("Keyboard Shortcut")
                }
                SegmentedButton(
                    selected = isConsumerMedia,
                    onClick = { isConsumerMedia = true },
                    shape = SegmentedButtonDefaults.itemShape(1, 2)
                ) {
                    Text("Media Action")
                }
            }

            if (!isConsumerMedia) {
                Text(
                    text = "Modifiers",
                    style = MaterialTheme.typography.titleSmall
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val modOptions = listOf(
                        "Ctrl" to HidKeyCodes.MOD_LEFT_CTRL,
                        "Alt" to HidKeyCodes.MOD_LEFT_ALT,
                        "Shift" to HidKeyCodes.MOD_LEFT_SHIFT,
                        "Win" to HidKeyCodes.MOD_LEFT_GUI
                    )
                    modOptions.forEach { (modName, bit) ->
                        val active = (modifierMask and bit) != 0
                        FilterChip(
                            selected = active,
                            onClick = {
                                modifierMask = if (active) modifierMask and bit.inv() else modifierMask or bit
                            },
                            label = { Text(modName) }
                        )
                    }
                }
            }

            Column {
                Text(
                    text = if (isConsumerMedia) "Media Key" else "Primary Key",
                    style = MaterialTheme.typography.titleSmall
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedButton(
                    onClick = { keyDropdownExpanded = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("macro_key_picker_button")
                ) {
                    Text(selectedKeyLabel)
                }
                DropdownMenu(
                    expanded = keyDropdownExpanded,
                    onDismissRequest = { keyDropdownExpanded = false },
                    modifier = Modifier.height(320.dp)
                ) {
                    val options = if (isConsumerMedia) HidKeyCodes.selectableConsumerKeys else HidKeyCodes.selectableKeys
                    options.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option.label) },
                            onClick = {
                                if (isConsumerMedia) consumerUsage = option.code else keyCode = option.code
                                keyDropdownExpanded = false
                            }
                        )
                    }
                }
            }

            Text(
                text = "Category",
                style = MaterialTheme.typography.titleSmall
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MacroCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = category == cat.name,
                        onClick = { category = cat.name },
                        label = { Text(cat.displayName) }
                    )
                }
            }

            Text(
                text = "Icon",
                style = MaterialTheme.typography.titleSmall
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MacroIconMapper.options.forEach { option ->
                    val selected = iconKey == option.key
                    Surface(
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .size(48.dp)
                            .clickable { iconKey = option.key }
                    ) {
                        Icon(
                            imageVector = option.icon,
                            contentDescription = option.label,
                            tint = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Pin to Touchpad Bar", style = MaterialTheme.typography.bodyLarge)
                    Text(
                        text = "Keep one-tap access directly above the touchpad",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = isPinned, onCheckedChange = { isPinned = it })
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (initialMacro != null && onDelete != null) {
                    TextButton(
                        onClick = {
                            onDelete(initialMacro.id)
                            onDismiss()
                        },
                        modifier = Modifier.testTag("delete_macro_button")
                    ) {
                        Text("Delete", color = MaterialTheme.colorScheme.error)
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                OutlinedButton(onClick = onDismiss) {
                    Text("Cancel")
                }
                Button(
                    enabled = label.isNotBlank(),
                    onClick = {
                        onSave(
                            MacroEntity(
                                id = initialMacro?.id ?: 0,
                                label = label.trim(),
                                category = category,
                                modifierMask = if (isConsumerMedia) 0 else modifierMask,
                                keyCode = if (isConsumerMedia) 0 else keyCode,
                                isConsumerMedia = isConsumerMedia,
                                consumerUsage = if (isConsumerMedia) consumerUsage else 0,
                                iconKey = iconKey,
                                isPinned = isPinned,
                                sortOrder = initialMacro?.sortOrder ?: 100
                            )
                        )
                        onDismiss()
                    },
                    modifier = Modifier.testTag("save_macro_button")
                ) {
                    Text("Save")
                }
            }
        }
    }
}
