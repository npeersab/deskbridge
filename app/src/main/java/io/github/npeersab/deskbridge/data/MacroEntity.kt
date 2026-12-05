package io.github.npeersab.deskbridge.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class MacroCategory(val displayName: String) {
    SYSTEM("System"),
    EDITING("Editing"),
    WINDOW("Windows"),
    MEDIA("Media"),
    CUSTOM("Custom")
}

@Entity(tableName = "macros")
data class MacroEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val label: String,
    val category: String = MacroCategory.CUSTOM.name,
    val modifierMask: Int = 0,
    val keyCode: Int = 0,
    val isConsumerMedia: Boolean = false,
    val consumerUsage: Int = 0,
    val iconKey: String = "bolt",
    val isPinned: Boolean = false,
    val sortOrder: Int = 0
)
