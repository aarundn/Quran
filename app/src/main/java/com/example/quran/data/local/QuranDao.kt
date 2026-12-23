package com.example.quran.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.quran.domain.model.LastRead
import com.example.quran.domain.model.Riwaya
import kotlinx.coroutines.flow.Flow

@Dao
interface QuranDao {

    @Query("SELECT * FROM quran_surah WHERE riwaya = :riwaya ORDER BY number")
    fun surahs(riwaya: Riwaya): Flow<List<QuranSurahEntity>>

    @Query("SELECT * FROM quran_ayah WHERE riwaya = :riwaya AND surah = :surah ORDER BY number")
    fun ayahs(riwaya: Riwaya, surah: Int): Flow<List<QuranAyahEntity>>

    @Query("SELECT * FROM quran_ayah WHERE riwaya = :riwaya ORDER BY surah, number")
    suspend fun allAyahs(riwaya: Riwaya): List<QuranAyahEntity>

    // Four ayahs of Warsh end on the next page, so their last line has a smaller number than their first.
    @Query(
        """
        SELECT * FROM quran_ayah
        WHERE riwaya = :riwaya AND (page = :page OR (page = :page - 1 AND lineEnd < lineStart))
        ORDER BY surah, number
        """
    )
    suspend fun pageAyahs(riwaya: Riwaya, page: Int): List<QuranAyahEntity>

    @Query("SELECT surah, juz, page FROM quran_ayah WHERE riwaya = :riwaya ORDER BY surah, number")
    suspend fun ayahPlaces(riwaya: Riwaya): List<AyahPlace>

    @Query("SELECT EXISTS(SELECT 1 FROM quran_surah WHERE riwaya = :riwaya)")
    suspend fun hasText(riwaya: Riwaya): Boolean

    @Query(
        """
        SELECT s.number AS surahNumber, s.name AS surahName, s.englishName AS surahEnglishName,
            a.number AS ayahNumber, s.ayahCount AS ayahCount, a.page AS page
        FROM last_read r
        JOIN quran_surah s ON s.riwaya = r.riwaya AND s.number = r.surah
        JOIN quran_ayah a ON a.riwaya = r.riwaya AND a.surah = r.surah AND a.number = r.ayah
        WHERE r.riwaya = :riwaya
        """
    )
    fun lastRead(riwaya: Riwaya): Flow<LastRead?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveLastRead(lastRead: LastReadEntity)

    @Query("SELECT page FROM page_bookmark WHERE riwaya = :riwaya ORDER BY page")
    fun bookmarks(riwaya: Riwaya): Flow<List<Int>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addBookmark(bookmark: PageBookmarkEntity)

    @Delete
    suspend fun removeBookmark(bookmark: PageBookmarkEntity)

    @Query(
        """
        SELECT a.* FROM ayah_bookmark b
        JOIN quran_ayah a ON a.riwaya = b.riwaya AND a.surah = b.surah AND a.number = b.ayah
        WHERE b.riwaya = :riwaya
        ORDER BY a.surah, a.number
        """
    )
    fun ayahBookmarks(riwaya: Riwaya): Flow<List<QuranAyahEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addAyahBookmark(bookmark: AyahBookmarkEntity)

    @Delete
    suspend fun removeAyahBookmark(bookmark: AyahBookmarkEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSurahs(surahs: List<QuranSurahEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAyahs(ayahs: List<QuranAyahEntity>)

    @Transaction
    suspend fun saveText(surahs: List<QuranSurahEntity>, ayahs: List<QuranAyahEntity>) {
        insertAyahs(ayahs)
        insertSurahs(surahs)
    }
}
