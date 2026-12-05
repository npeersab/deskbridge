package io.github.npeersab.deskbridge.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.ScreenshotMonitor
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.ui.graphics.vector.ImageVector

data class MacroIconOption(val key: String, val label: String, val icon: ImageVector)

object MacroIconMapper {
    val options: List<MacroIconOption> = listOf(
        MacroIconOption("bolt", "Bolt", Icons.Rounded.Bolt),
        MacroIconOption("swap", "Switch", Icons.Rounded.SwapHoriz),
        MacroIconOption("desktop", "Desktop", Icons.Rounded.DesktopWindows),
        MacroIconOption("copy", "Copy", Icons.Rounded.ContentCopy),
        MacroIconOption("paste", "Paste", Icons.Rounded.ContentPaste),
        MacroIconOption("undo", "Undo", Icons.AutoMirrored.Rounded.Undo),
        MacroIconOption("terminal", "System", Icons.Rounded.Terminal),
        MacroIconOption("screenshot", "Capture", Icons.Rounded.ScreenshotMonitor),
        MacroIconOption("lock", "Lock", Icons.Rounded.Lock),
        MacroIconOption("close", "Close", Icons.Rounded.Close),
        MacroIconOption("power", "Quit", Icons.Rounded.PowerSettingsNew),
        MacroIconOption("media", "Media", Icons.Rounded.MusicNote),
        MacroIconOption("apps", "Apps", Icons.Rounded.Apps)
    )

    fun resolve(key: String): ImageVector {
        return options.firstOrNull { it.key == key }?.icon ?: Icons.Rounded.Bolt
    }
}
