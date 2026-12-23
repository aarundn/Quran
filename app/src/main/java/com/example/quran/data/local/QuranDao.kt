package com.example.quran.data.local

import androidx.room.Dao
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

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSurahs(surahs: List<QuranSurahEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAyahs(ayahs: List<QuranAyahEntity>)

    /** All or nothing, so an interrupted save never leaves half a Quran. */
    @Transaction
    suspend fun saveText(surahs: List<QuranSurahEntity>, ayahs: List<QuranAyahEntity>) {
        insertAyahs(ayahs)
        insertSurahs(surahs)
    }
}
