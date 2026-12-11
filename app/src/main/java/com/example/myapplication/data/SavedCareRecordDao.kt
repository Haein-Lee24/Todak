package com.example.myapplication.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedCareRecordDao {

    @Insert
    suspend fun insert(record: SavedCareRecord): Long
/*날자와 반려동물 함께 조회*/

    @Query(
        """
    SELECT * FROM care_records
    WHERE recordDate = :date AND petId = :petId
    ORDER BY recordId DESC
    """
    )
    fun getRecordsByDate(
        date: String,
        petId: String
    ): Flow<List<SavedCareRecord>>

    @Update
    suspend fun update(record: SavedCareRecord)

    @Delete
    suspend fun delete(record: SavedCareRecord)

    @Query("SELECT * FROM care_records WHERE recordId = :recordId LIMIT 1")
    fun getRecordById(recordId: Int): Flow<SavedCareRecord?>
}