package io.github.npeersab.deskbridge.data

import io.github.npeersab.deskbridge.hid.HidKeyCodes
import kotlinx.coroutines.flow.Flow

class MacroRepository(private val macroDao: MacroDao) {

    val allMacros: Flow<List<MacroEntity>> = macroDao.getAllMacros()

    suspend fun ensureStarterMacrosSeeded() {
        if (macroDao.countMacros() == 0) {
            macroDao.insertAll(starterMacros())
        }
    }

    suspend fun saveMacro(macro: MacroEntity) {
        if (macro.id == 0) {
            macroDao.insertMacro(macro)
        } else {
            macroDao.updateMacro(macro)
        }
    }

    suspend fun togglePinned(macro: MacroEntity) {
        macroDao.updateMacro(macro.copy(isPinned = !macro.isPinned))
    }

    suspend fun deleteMacro(id: Int) {
        macroDao.deleteById(id)
    }

    private fun starterMacros(): List<MacroEntity> = listOf(
        MacroEntity(
            label = "Switch App",
            category = MacroCategory.WINDOW.name,
            modifierMask = HidKeyCodes.MOD_LEFT_ALT,
            keyCode = HidKeyCodes.KEY_TAB,
            iconKey = "swap",
            isPinned = true,
            sortOrder = 1
        ),
        MacroEntity(
            label = "Show Desktop",
            category = MacroCategory.WINDOW.name,
            modifierMask = HidKeyCodes.MOD_LEFT_GUI,
            keyCode = HidKeyCodes.KEY_D,
            iconKey = "desktop",
            isPinned = true,
            sortOrder = 2
        ),
        MacroEntity(
            label = "Copy",
            category = MacroCategory.EDITING.name,
            modifierMask = HidKeyCodes.MOD_LEFT_CTRL,
            keyCode = HidKeyCodes.KEY_C,
            iconKey = "copy",
            isPinned = true,
            sortOrder = 3
        ),
        MacroEntity(
            label = "Paste",
            category = MacroCategory.EDITING.name,
            modifierMask = HidKeyCodes.MOD_LEFT_CTRL,
            keyCode = HidKeyCodes.KEY_V,
            iconKey = "paste",
            isPinned = true,
            sortOrder = 4
        ),
        MacroEntity(
            label = "Undo",
            category = MacroCategory.EDITING.name,
            modifierMask = HidKeyCodes.MOD_LEFT_CTRL,
            keyCode = HidKeyCodes.KEY_Z,
            iconKey = "undo",
            isPinned = false,
            sortOrder = 5
        ),
        MacroEntity(
            label = "Task Manager",
            category = MacroCategory.SYSTEM.name,
            modifierMask = HidKeyCodes.MOD_LEFT_CTRL or HidKeyCodes.MOD_LEFT_SHIFT,
            keyCode = HidKeyCodes.KEY_ESC,
            iconKey = "terminal",
            isPinned = true,
            sortOrder = 6
        ),
        MacroEntity(
            label = "Screenshot",
            category = MacroCategory.SYSTEM.name,
            modifierMask = HidKeyCodes.MOD_LEFT_GUI or HidKeyCodes.MOD_LEFT_SHIFT,
            keyCode = HidKeyCodes.KEY_S,
            iconKey = "screenshot",
            isPinned = false,
            sortOrder = 7
        ),
        MacroEntity(
            label = "Lock PC",
            category = MacroCategory.SYSTEM.name,
            modifierMask = HidKeyCodes.MOD_LEFT_GUI,
            keyCode = HidKeyCodes.KEY_L,
            iconKey = "lock",
            isPinned = false,
            sortOrder = 8
        ),
        MacroEntity(
            label = "Close Tab",
            category = MacroCategory.WINDOW.name,
            modifierMask = HidKeyCodes.MOD_LEFT_CTRL,
            keyCode = HidKeyCodes.KEY_W,
            iconKey = "close",
            isPinned = false,
            sortOrder = 9
        ),
        MacroEntity(
            label = "Close App",
            category = MacroCategory.WINDOW.name,
            modifierMask = HidKeyCodes.MOD_LEFT_ALT,
            keyCode = HidKeyCodes.KEY_F4,
            iconKey = "power",
            isPinned = false,
            sortOrder = 10
        )
    )
}
