package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.PaperEntry

@Database(entities = [PaperEntry::class], version = 1, exportSchema = false)
abstract class AlMarksDatabase : RoomDatabase() {
    abstract fun paperDao(): PaperDao

    companion object {
        @Volatile
        private var INSTANCE: AlMarksDatabase? = null

        fun getInstance(context: Context): AlMarksDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AlMarksDatabase::class.java,
                    "al_marks_database",
                ).build().also { INSTANCE = it }
            }
        }
    }
}
