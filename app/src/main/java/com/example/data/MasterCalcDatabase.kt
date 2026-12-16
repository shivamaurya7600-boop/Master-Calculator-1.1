package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [HistoryEntity::class, NoteEntity::class],
    version = 1,
    exportSchema = false
)
abstract class MasterCalcDatabase : RoomDatabase() {
    abstract fun historyDao(): HistoryDao
    abstract fun noteDao(): NoteDao

    companion object {
        @Volatile
        private var INSTANCE: MasterCalcDatabase? = null

        fun getInstance(context: Context): MasterCalcDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MasterCalcDatabase::class.java,
                    "master_calculator_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
