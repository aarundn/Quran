package com.example.quran.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [QuranSurahEntity::class, QuranAyahEntity::class, LastReadEntity::class, PageBookmarkEntity::class],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun quranDao(): QuranDao
}

val addPageBookmarks = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) = db.execSQL(
        "CREATE TABLE IF NOT EXISTS `page_bookmark` (`riwaya` TEXT NOT NULL, `page` INTEGER NOT NULL, PRIMARY KEY(`riwaya`, `page`))"
    )
}
