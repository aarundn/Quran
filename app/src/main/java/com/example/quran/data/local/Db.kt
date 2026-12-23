package com.example.quran.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [QuranSurahEntity::class, QuranAyahEntity::class, LastReadEntity::class],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun quranDao(): QuranDao
}
