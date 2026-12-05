package io.github.npeersab.deskbridge.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [MacroEntity::class], version = 1, exportSchema = false)
abstract class DeskBridgeDatabase : RoomDatabase() {
    abstract fun macroDao(): MacroDao

    companion object {
        @Volatile
        private var INSTANCE: DeskBridgeDatabase? = null

        fun getInstance(context: Context): DeskBridgeDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    DeskBridgeDatabase::class.java,
                    "deskbridge.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
