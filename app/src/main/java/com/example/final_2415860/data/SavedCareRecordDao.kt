package com.example.final_2415860.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import androidx.room.OnConflictStrategy

@Dao
interface SavedCareRecordDao {

    @Query("""
    SELECT * FROM care_records
    WHERE recordDate = :date
      AND category NOT IN ('condition', 'personal_memo')
    """)
    fun getDailyCareItems(date: String): Flow<List<SavedCareRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun savePersonalMemo(record: SavedCareRecord)

    @Insert
    suspend fun insert(record: SavedCareRecord): Long

    @Query("SELECT * FROM care_records WHERE recordDate = :date ORDER BY recordId DESC")
    fun getRecordsByDate(date: String): Flow<List<SavedCareRecord>>

    @Query("""
    SELECT * FROM care_records
    WHERE category = 'condition'
    ORDER BY recordDate DESC, recordId DESC
    LIMIT 1
    """)

    fun getLatestCondition(): Flow<SavedCareRecord?>

    @Update
    suspend fun update(record: SavedCareRecord)

    @Delete
    suspend fun delete(record: SavedCareRecord)

    @Query("SELECT * FROM care_records WHERE recordId = :recordId LIMIT 1")
    fun getRecordById(recordId: Int): Flow<SavedCareRecord?>
}