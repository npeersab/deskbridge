package io.github.npeersab.deskbridge.ui.sheets

import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import io.github.npeersab.deskbridge.data.ControlSettings
import io.github.npeersab.deskbridge.ui.theme.ThemeMode
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    settings: ControlSettings,
    onPointerSensitivityChange: (Float) -> Unit,
    onScrollSensitivityChange: (Float) -> Unit,
    onNaturalScrollingChange: (Boolean) -> Unit,
    onTapToClickChange: (Boolean) -> Unit,
    onEdgeScrollBarChange: (Boolean) -> Unit,
    onHapticsEnabledChange: (Boolean) -> Unit,
    onKeepScreenOnChange: (Boolean) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Controller Settings",
                style = MaterialTheme.typography.headlineSmall
            )

            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Touchpad & Pointer",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )

                    SliderSettingRow(
                        label = "Pointer Sensitivity",
                        valueText = "${((settings.pointerSensitivity * 10).roundToInt() / 10f)}x",
                        value = settings.pointerSensitivity,
                        valueRange = 0.4f..3.0f,
                        onValueChange = onPointerSensitivityChange,
                        testTag = "pointer_sensitivity_slider"
                    )

                    SliderSettingRow(
                        label = "Scroll Speed",
                        valueText = "${((settings.scrollSensitivity * 10).roundToInt() / 10f)}x",
                        value = settings.scrollSensitivity,
                        valueRange = 0.4f..2.5f,
                        onValueChange = onScrollSensitivityChange,
                        testTag = "scroll_sensitivity_slider"
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    SwitchSettingRow(
                        title = "Tap to Click",
                        subtitle = "Single-finger tap sends Left Click; two-finger tap sends Right Click",
                        checked = settings.tapToClick,
                        onCheckedChange = onTapToClickChange,
                        testTag = "tap_to_click_switch"
                    )

                    SwitchSettingRow(
                        title = "Natural Scrolling",
                        subtitle = "Reverse two-finger scroll direction (macOS-style)",
                        checked = settings.naturalScrolling,
                        onCheckedChange = onNaturalScrollingChange,
                        testTag = "natural_scroll_switch"
                    )

                    SwitchSettingRow(
                        title = "Right-Edge Scroll Strip",
                        subtitle = "Show a dedicated one-finger vertical scroll rail on the touchpad",
                        checked = settings.showEdgeScrollBar,
                        onCheckedChange = onEdgeScrollBarChange,
                        testTag = "edge_scroll_switch"
                    )
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Ergonomics & Theme",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )

                    SwitchSettingRow(
                        title = "Haptic Feedback",
                        subtitle = "Subtle tactile clicks on keys, macros, and mouse buttons",
                        checked = settings.hapticsEnabled,
                        onCheckedChange = onHapticsEnabledChange,
                        testTag = "haptics_switch"
                    )

                    SwitchSettingRow(
                        title = "Keep Screen Awake",
                        subtitle = "Prevent display timeout while controlling your PC",
                        checked = settings.keepScreenOn,
                        onCheckedChange = onKeepScreenOnChange,
                        testTag = "keep_awake_switch"
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Appearance",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            ThemeMode.entries.forEachIndexed { index, mode ->
                                SegmentedButton(
                                    selected = settings.themeMode == mode,
                                    onClick = { onThemeModeChange(mode) },
                                    shape = SegmentedButtonDefaults.itemShape(
                                        index = index,
                                        count = ThemeMode.entries.size
                                    )
                                ) {
                                    Text(
                                        text = when (mode) {
                                            ThemeMode.SYSTEM -> "Auto"
                                            ThemeMode.LIGHT -> "Light"
                                            ThemeMode.DARK -> "Dark"
                                        }
                                    )
                                }
                            }
                        }
                    }

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        SwitchSettingRow(
                            title = "Material You Dynamic Color",
                            subtitle = "Adapt app colors to your device wallpaper palette",
                            checked = settings.dynamicColor,
                            onCheckedChange = onDynamicColorChange,
                            testTag = "dynamic_color_switch"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SliderSettingRow(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    testTag: String
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun SwitchSettingRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}
