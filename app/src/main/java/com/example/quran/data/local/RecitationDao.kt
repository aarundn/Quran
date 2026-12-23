package com.example.quran.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.example.quran.domain.model.Riwaya
import kotlinx.coroutines.flow.Flow

@Dao
interface RecitationDao {

    @Query("SELECT * FROM recitation WHERE riwaya = :riwaya ORDER BY reciter, id")
    fun recitations(riwaya: Riwaya): Flow<List<RecitationEntity>>

    @Query("DELETE FROM recitation")
    suspend fun deleteAll()

    @Insert
    suspend fun insert(recitations: List<RecitationEntity>)

    @Transaction
    suspend fun replaceAll(recitations: List<RecitationEntity>) {
        deleteAll()
        insert(recitations)
    }
}
