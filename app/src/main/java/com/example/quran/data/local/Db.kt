package com.example.quran.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [QuranSurahEntity::class, QuranAyahEntity::class, LastReadEntity::class, PageBookmarkEntity::class, RecitationEntity::class],
    version = 6,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun quranDao(): QuranDao
    abstract fun recitationDao(): RecitationDao
}

val addPageBookmarks = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) = db.execSQL(
        "CREATE TABLE IF NOT EXISTS `page_bookmark` (`riwaya` TEXT NOT NULL, `page` INTEGER NOT NULL, PRIMARY KEY(`riwaya`, `page`))"
    )
}

val addRecitations = object : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) = db.execSQL(
        "CREATE TABLE IF NOT EXISTS `recitation` (`id` INTEGER NOT NULL, `riwaya` TEXT NOT NULL, `reciter` TEXT NOT NULL, `englishReciter` TEXT NOT NULL, " +
            "`style` TEXT NOT NULL, `englishStyle` TEXT NOT NULL, `server` TEXT NOT NULL, `surahs` TEXT NOT NULL, PRIMARY KEY(`id`))"
    )
}
