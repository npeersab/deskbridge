package io.github.npeersab.deskbridge.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.BrightnessLow
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.npeersab.deskbridge.data.ControlSettings
import io.github.npeersab.deskbridge.data.MacroCategory
import io.github.npeersab.deskbridge.data.MacroEntity
import io.github.npeersab.deskbridge.hid.HidKeyCodes
import io.github.npeersab.deskbridge.ui.components.MacroIconMapper

@Composable
fun MediaMacrosScreen(
    macros: List<MacroEntity>,
    settings: ControlSettings,
    onSendConsumerMedia: (Int) -> Unit,
    onExecuteMacro: (MacroEntity) -> Unit,
    onTogglePin: (MacroEntity) -> Unit,
    onCreateMacro: () -> Unit,
    onEditMacro: (MacroEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    var selectedCategory by remember { mutableStateOf<String?>(null) }

    val filteredMacros = remember(macros, selectedCategory) {
        if (selectedCategory == null) macros
        else macros.filter { it.category == selectedCategory }
    }

    fun triggerHaptic() {
        if (settings.hapticsEnabled) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = onCreateMacro,
                modifier = Modifier.testTag("add_macro_fab")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Create custom macro"
                )
            }
        }
    ) { innerPadding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 156.dp),
            contentPadding = PaddingValues(
                start = 14.dp,
                end = 14.dp,
                top = 10.dp,
                bottom = innerPadding.calculateBottomPadding() + 84.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                MediaDeckCard(
                    onMediaTap = { usage ->
                        triggerHaptic()
                        onSendConsumerMedia(usage)
                    }
                )
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Shortcuts & Custom Macros",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = selectedCategory == null,
                                onClick = { selectedCategory = null },
                                label = { Text("All") }
                            )
                        }
                        items(MacroCategory.entries) { cat ->
                            FilterChip(
                                selected = selectedCategory == cat.name,
                                onClick = {
                                    selectedCategory = if (selectedCategory == cat.name) null else cat.name
                                },
                                label = { Text(cat.displayName) }
                            )
                        }
                    }
                }
            }

            items(filteredMacros, key = { it.id }) { macro ->
                MacroCard(
                    macro = macro,
                    onExecute = {
                        triggerHaptic()
                        onExecuteMacro(macro)
                    },
                    onTogglePin = { onTogglePin(macro) },
                    onEdit = { onEditMacro(macro) }
                )
            }
        }
    }
}

@Composable
private fun MediaDeckCard(
    onMediaTap: (Int) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Media & Volume",
                style = MaterialTheme.typography.titleMedium
            )

            // Transport controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalIconButton(
                    onClick = { onMediaTap(HidKeyCodes.CONSUMER_PREV_TRACK) },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("media_prev_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = "Previous track"
                    )
                }

                FilledIconButton(
                    onClick = { onMediaTap(HidKeyCodes.CONSUMER_PLAY_PAUSE) },
                    shape = CircleShape,
                    modifier = Modifier
                        .size(60.dp)
                        .testTag("media_play_pause_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Play or pause",
                        modifier = Modifier.size(30.dp)
                    )
                }

                FilledTonalIconButton(
                    onClick = { onMediaTap(HidKeyCodes.CONSUMER_NEXT_TRACK) },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("media_next_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Next track"
                    )
                }

                FilledTonalIconButton(
                    onClick = { onMediaTap(HidKeyCodes.CONSUMER_STOP) },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("media_stop_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Stop,
                        contentDescription = "Stop playback"
                    )
                }
            }

            // Volume & Brightness bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MediaCompactAction(
                    icon = Icons.AutoMirrored.Rounded.VolumeDown,
                    label = "Vol -",
                    onClick = { onMediaTap(HidKeyCodes.CONSUMER_VOLUME_DOWN) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("media_vol_down")
                )
                MediaCompactAction(
                    icon = Icons.AutoMirrored.Rounded.VolumeOff,
                    label = "Mute",
                    onClick = { onMediaTap(HidKeyCodes.CONSUMER_MUTE) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("media_mute")
                )
                MediaCompactAction(
                    icon = Icons.AutoMirrored.Rounded.VolumeUp,
                    label = "Vol +",
                    onClick = { onMediaTap(HidKeyCodes.CONSUMER_VOLUME_UP) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("media_vol_up")
                )
                MediaCompactAction(
                    icon = Icons.Rounded.BrightnessLow,
                    label = "Dim",
                    onClick = { onMediaTap(HidKeyCodes.CONSUMER_BRIGHTNESS_DOWN) },
                    modifier = Modifier.weight(1f)
                )
                MediaCompactAction(
                    icon = Icons.Rounded.BrightnessHigh,
                    label = "Bright",
                    onClick = { onMediaTap(HidKeyCodes.CONSUMER_BRIGHTNESS_UP) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun MediaCompactAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(14.dp),
        modifier = modifier.height(54.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun MacroCard(
    macro: MacroEntity,
    onExecute: () -> Unit,
    onTogglePin: () -> Unit,
    onEdit: () -> Unit
) {
    val badge = remember(macro) {
        HidKeyCodes.formatShortcutBadge(
            modifierMask = macro.modifierMask,
            keyCode = macro.keyCode,
            isConsumerMedia = macro.isConsumerMedia,
            consumerUsage = macro.consumerUsage
        )
    }

    Card(
        onClick = onExecute,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("macro_card_${macro.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = MacroIconMapper.resolve(macro.iconKey),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(8.dp)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onTogglePin,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PushPin,
                            contentDescription = if (macro.isPinned) "Unpin from touchpad" else "Pin to touchpad",
                            tint = if (macro.isPinned) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            },
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit macro",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Text(
                text = macro.label,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                )
            }
        }
    }
}
