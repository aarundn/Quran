package com.example.quran.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        QuranSurahEntity::class, QuranAyahEntity::class, LastReadEntity::class,
        PageBookmarkEntity::class, AyahBookmarkEntity::class, RecitationEntity::class, AyahTimingEntity::class,
    ],
    version = 8,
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

val addAyahTimings = object : Migration(6, 7) {
    override fun migrate(db: SupportSQLiteDatabase) = db.execSQL(
        "CREATE TABLE IF NOT EXISTS `ayah_timing` (`recitationId` INTEGER NOT NULL, `surah` INTEGER NOT NULL, `ayah` INTEGER NOT NULL, " +
            "`startMs` INTEGER NOT NULL, `endMs` INTEGER NOT NULL, PRIMARY KEY(`recitationId`, `surah`, `ayah`))"
    )
}

val addAyahBookmarks = object : Migration(7, 8) {
    override fun migrate(db: SupportSQLiteDatabase) = db.execSQL(
        "CREATE TABLE IF NOT EXISTS `ayah_bookmark` (`riwaya` TEXT NOT NULL, `surah` INTEGER NOT NULL, `ayah` INTEGER NOT NULL, " +
            "PRIMARY KEY(`riwaya`, `surah`, `ayah`))"
    )
}
