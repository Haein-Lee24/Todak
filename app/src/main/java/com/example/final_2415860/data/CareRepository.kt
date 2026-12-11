package com.example.final_2415860.data

import com.example.final_2415860.network.CareApiService
import com.example.final_2415860.network.CareItemResponse
import kotlinx.coroutines.flow.Flow


interface CareRepository {
    suspend fun getCareItems(): List<CareItemResponse>
    suspend fun saveCareRecord(record: SavedCareRecord): Long
    fun getRecordsByDate(date: String): Flow<List<SavedCareRecord>>
    fun getRecordById(recordId: Int): Flow<SavedCareRecord?>
    suspend fun updateCareRecord(record: SavedCareRecord)
    suspend fun deleteCareRecord(record: SavedCareRecord)
    fun getLatestCondition(): Flow<SavedCareRecord?>

    fun getDailyCareItems(date: String): Flow<List<SavedCareRecord>>
    suspend fun savePersonalMemo(record: SavedCareRecord)
}

class NetworkCareRepository(
    private val apiService: CareApiService,
    private val careItemsUrl: String,
    private val dao: SavedCareRecordDao
) : CareRepository {

    override suspend fun saveCareRecord(record: SavedCareRecord): Long {
        return dao.insert(record)
    }

    override fun getRecordsByDate(date: String): Flow<List<SavedCareRecord>> {
        return dao.getRecordsByDate(date)
    }

    override suspend fun getCareItems(): List<CareItemResponse> {
        return apiService.getCareItems(careItemsUrl)
    }

    override fun getRecordById(recordId: Int): Flow<SavedCareRecord?> {
        return dao.getRecordById(recordId)
    }

    override suspend fun updateCareRecord(record: SavedCareRecord) {
        dao.update(record)
    }

    override suspend fun deleteCareRecord(record: SavedCareRecord) {
        dao.delete(record)
    }

    override fun getLatestCondition(): Flow<SavedCareRecord?> {
        return dao.getLatestCondition()
    }

    override fun getDailyCareItems(date: String): Flow<List<SavedCareRecord>> {
        return dao.getDailyCareItems(date)
    }

    override suspend fun savePersonalMemo(record: SavedCareRecord) {
        dao.savePersonalMemo(record)
    }
}

