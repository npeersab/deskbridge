package io.github.npeersab.deskbridge.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.BluetoothSearching
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.npeersab.deskbridge.data.ControlSettings
import io.github.npeersab.deskbridge.data.MacroEntity
import io.github.npeersab.deskbridge.hid.ConnectionState
import io.github.npeersab.deskbridge.hid.HidConstants
import io.github.npeersab.deskbridge.ui.components.MacroIconMapper
import kotlin.math.hypot

@Composable
fun TouchpadScreen(
    connectionState: ConnectionState,
    settings: ControlSettings,
    pinnedMacros: List<MacroEntity>,
    activeMouseButtons: Int,
    onMove: (Float, Float) -> Unit,
    onScroll: (Float, Float) -> Unit,
    onResetAccumulators: () -> Unit,
    onLeftClick: () -> Unit,
    onRightClick: () -> Unit,
    onMiddleClick: () -> Unit,
    onButtonHeld: (Int, Boolean) -> Unit,
    onExecuteMacro: (MacroEntity) -> Unit,
    onOpenBluetoothSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    var touchPoint by remember { mutableStateOf<Offset?>(null) }
    var isDraggingWithHold by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        AnimatedVisibility(visible = connectionState !is ConnectionState.Connected) {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onOpenBluetoothSheet)
                    .testTag("pair_banner_card")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.BluetoothSearching,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Pair or Connect Your PC",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = "Tap here to connect via native Bluetooth HID",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Open Bluetooth pairing",
                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        if (pinnedMacros.isNotEmpty()) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(pinnedMacros, key = { it.id }) { macro ->
                    AssistChip(
                        onClick = {
                            if (settings.hapticsEnabled) {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            }
                            onExecuteMacro(macro)
                        },
                        label = {
                            Text(
                                text = macro.label,
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = MacroIconMapper.resolve(macro.iconKey),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        ),
                        modifier = Modifier.testTag("pinned_macro_${macro.id}")
                    )
                }
            }
        }

        // Main Precision Touchpad + Optional Edge Scroll Rail
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
            val rippleColor = MaterialTheme.colorScheme.primary
            val surfaceTop = MaterialTheme.colorScheme.surfaceContainerLow
            val surfaceBottom = MaterialTheme.colorScheme.surfaceContainerHigh

            var lastTapReleaseTime by remember { mutableStateOf(0L) }

            Surface(
                shape = RoundedCornerShape(22.dp),
                tonalElevation = 2.dp,
                color = Color.Transparent,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.verticalGradient(listOf(surfaceTop, surfaceBottom))
                    )
                    .pointerInput(settings.tapToClick, settings.hapticsEnabled) {
                        awaitEachGesture {
                            val firstDown = awaitFirstDown(requireUnconsumed = false)
                            val downTime = System.currentTimeMillis()
                            var maxPointers = 1
                            var totalTravel = 0f
                            val isDoubleTapHold = settings.tapToClick &&
                                (downTime - lastTapReleaseTime) < 230L

                            if (isDoubleTapHold) {
                                isDraggingWithHold = true
                                onButtonHeld(HidConstants.MOUSE_BUTTON_LEFT, true)
                                if (settings.hapticsEnabled) {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                            }

                            touchPoint = firstDown.position
                            onResetAccumulators()

                            while (true) {
                                val event = awaitPointerEvent()
                                val pressedChanges = event.changes.filter { it.pressed }
                                if (pressedChanges.isEmpty()) break

                                if (pressedChanges.size > maxPointers) {
                                    maxPointers = pressedChanges.size
                                }

                                if (pressedChanges.size == 1 && maxPointers == 1) {
                                    val change = pressedChanges.first()
                                    touchPoint = change.position
                                    val delta = change.positionChange()
                                    if (delta != Offset.Zero) {
                                        totalTravel += hypot(delta.x, delta.y)
                                        onMove(delta.x, delta.y)
                                        change.consume()
                                    }
                                } else if (pressedChanges.size >= 2) {
                                    var sumDx = 0f
                                    var sumDy = 0f
                                    pressedChanges.forEach { ch ->
                                        val d = ch.positionChange()
                                        sumDx += d.x
                                        sumDy += d.y
                                        ch.consume()
                                    }
                                    val avgDx = sumDx / pressedChanges.size
                                    val avgDy = sumDy / pressedChanges.size
                                    totalTravel += hypot(avgDx, avgDy)
                                    touchPoint = pressedChanges.first().position
                                    if (avgDx != 0f || avgDy != 0f) {
                                        onScroll(avgDx, avgDy)
                                    }
                                }
                            }

                            touchPoint = null
                            if (isDoubleTapHold) {
                                isDraggingWithHold = false
                                onButtonHeld(HidConstants.MOUSE_BUTTON_LEFT, false)
                            } else {
                                val duration = System.currentTimeMillis() - downTime
                                val wasTap = totalTravel < 16f && duration < 260L
                                if (wasTap && settings.tapToClick) {
                                    if (maxPointers >= 2) {
                                        if (settings.hapticsEnabled) {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        }
                                        onRightClick()
                                    } else {
                                        if (settings.hapticsEnabled) {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                        lastTapReleaseTime = System.currentTimeMillis()
                                        onLeftClick()
                                    }
                                }
                            }
                            onResetAccumulators()
                        }
                    }
                    .testTag("precision_touchpad_surface")
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val step = 28.dp.toPx()
                        var x = step
                        while (x < size.width) {
                            var y = step
                            while (y < size.height) {
                                drawCircle(
                                    color = gridColor,
                                    radius = 1.4.dp.toPx(),
                                    center = Offset(x, y)
                                )
                                y += step
                            }
                            x += step
                        }
                        touchPoint?.let { pt ->
                            drawCircle(
                                color = rippleColor.copy(alpha = 0.18f),
                                radius = 34.dp.toPx(),
                                center = pt
                            )
                            drawCircle(
                                color = rippleColor.copy(alpha = 0.55f),
                                radius = 7.dp.toPx(),
                                center = pt
                            )
                        }
                    }

                    // Subtle gesture guide in bottom-center
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TouchApp,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (isDraggingWithHold) {
                                "Dragging (Release to drop)"
                            } else {
                                "1-finger move/tap • 2-finger scroll/right-click"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                        )
                    }
                }
            }

            if (settings.showEdgeScrollBar) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .width(46.dp)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(18.dp))
                        .pointerInput(Unit) {
                            awaitEachGesture {
                                awaitFirstDown(requireUnconsumed = false)
                                onResetAccumulators()
                                while (true) {
                                    val event = awaitPointerEvent()
                                    val active = event.changes.firstOrNull { it.pressed } ?: break
                                    val delta = active.positionChange()
                                    if (delta.y != 0f) {
                                        onScroll(0f, delta.y)
                                        active.consume()
                                    }
                                }
                                onResetAccumulators()
                            }
                        }
                        .testTag("edge_scroll_strip")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SwapVert,
                            contentDescription = "Vertical scroll rail",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "S\nC\nR\nO\nL\nL",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        )
                        Icon(
                            imageVector = Icons.Rounded.SwapVert,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Ergonomic Left / Middle / Right physical-style mouse click bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MouseClickButton(
                label = "Left Click",
                isHeld = (activeMouseButtons and HidConstants.MOUSE_BUTTON_LEFT) != 0,
                hapticsEnabled = settings.hapticsEnabled,
                onPressChanged = { pressed -> onButtonHeld(HidConstants.MOUSE_BUTTON_LEFT, pressed) },
                modifier = Modifier
                    .weight(1.4f)
                    .testTag("mouse_left_button")
            )
            MouseClickButton(
                label = "Mid",
                isHeld = (activeMouseButtons and HidConstants.MOUSE_BUTTON_MIDDLE) != 0,
                hapticsEnabled = settings.hapticsEnabled,
                onPressChanged = { pressed ->
                    if (pressed) onMiddleClick()
                },
                modifier = Modifier
                    .weight(0.7f)
                    .testTag("mouse_middle_button")
            )
            MouseClickButton(
                label = "Right Click",
                isHeld = (activeMouseButtons and HidConstants.MOUSE_BUTTON_RIGHT) != 0,
                hapticsEnabled = settings.hapticsEnabled,
                onPressChanged = { pressed -> onButtonHeld(HidConstants.MOUSE_BUTTON_RIGHT, pressed) },
                modifier = Modifier
                    .weight(1.4f)
                    .testTag("mouse_right_button")
            )
        }
    }
}

@Composable
private fun MouseClickButton(
    label: String,
    isHeld: Boolean,
    hapticsEnabled: Boolean,
    onPressChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val scale by animateFloatAsState(
        targetValue = if (isHeld) 0.96f else 1f,
        animationSpec = spring(),
        label = "mouse_btn_scale"
    )

    Surface(
        color = if (isHeld) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        shape = RoundedCornerShape(16.dp),
        tonalElevation = if (isHeld) 4.dp else 1.dp,
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(16.dp))
            .pointerInput(hapticsEnabled) {
                detectTapGestures(
                    onPress = {
                        if (hapticsEnabled) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        onPressChanged(true)
                        tryAwaitRelease()
                        onPressChanged(false)
                    }
                )
            }
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = (8 * scale).dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = if (isHeld) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
        }
    }
}
