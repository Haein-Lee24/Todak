package com.example.myapplication.ui.screens

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.myapplication.R
import android.util.Log
import androidx.lifecycle.viewModelScope
import com.example.myapplication.network.CareApi
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import kotlinx.serialization.SerializationException
import com.example.myapplication.network.CareItemResponse
import com.example.myapplication.data.CareRepository
import android.database.sqlite.SQLiteException
import com.example.myapplication.data.SavedCareRecord
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.Calendar
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
class HomeViewModel(
    private val repository: CareRepository
) : ViewModel()  {
    var selectedCategory by mutableStateOf(R.string.category_all)
        private set

    private val careItemsUrl = "https://raw.githubusercontent.com/Haein-Lee24/Todak/refs/heads/master/care_items.json"

    var careLoadState by mutableStateOf(CareLoadState.Loading)
        private set

    var isSaving by mutableStateOf(false)
        private set

    var savedRecordId by mutableStateOf<Long?>(null)
        private set

    var saveFailed by mutableStateOf(false)
        private set

    private val recordsCalendar = Calendar.getInstance()
    private val recordsDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT)
    private val selectedDate = MutableStateFlow(
        recordsDateFormat.format(recordsCalendar.time)
    )

    @OptIn(ExperimentalCoroutinesApi::class)
    val recordsUiState = selectedDate
        .flatMapLatest { date ->
            repository.getRecordsByDate(date).map { records ->
                CareRecordsUiState(date = date, records = records)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CareRecordsUiState(selectedDate.value, emptyList())
        )

    val latestCondition = repository.getLatestCondition()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    fun moveRecordDate(days: Int) {
        recordsCalendar.add(Calendar.DAY_OF_MONTH, days)
        selectedDate.value = recordsDateFormat.format(recordsCalendar.time)
    }

    fun selectToday() {
        recordsCalendar.timeInMillis = System.currentTimeMillis()
        selectedDate.value = recordsDateFormat.format(recordsCalendar.time)
    }

    fun clearSaveResult() {
        savedRecordId = null
        saveFailed = false
    }

    fun addToTodayChecklist(item: CareItemResponse) {
        if (isSaving) return

        clearSaveResult()
        isSaving = true

        val today = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(Date())
        val record = SavedCareRecord(
            careItemId = item.id,
            title = item.title,
            category = item.category,
            recordDate = today
        )

        viewModelScope.launch {
            try {
                savedRecordId = repository.saveCareRecord(record)
            } catch (e: SQLiteException) {
                Log.e("CareDatabase", "돌봄 기록 저장 실패", e)
                saveFailed = true
            } finally {
                isSaving = false
            }
        }
    }

    init {
        loadCareItems()
    }

    private fun loadCareItems() {
        careLoadState = CareLoadState.Loading

        viewModelScope.launch {
            try {
                careItems = repository.getCareItems()
                careLoadState = CareLoadState.Success
            } catch (e: IOException) {
                Log.e("CareApi", "네트워크 연결 실패", e)
                careLoadState = CareLoadState.Error
            } catch (e: HttpException) {
                Log.e("CareApi", "HTTP 오류 ${e.code()}", e)
                careLoadState = CareLoadState.Error
            } catch (e: SerializationException) {
                Log.e("CareApi", "JSON 변환 실패", e)
                careLoadState = CareLoadState.Error
            }
        }
    }

    fun retryCareItems() {
        if (careLoadState == CareLoadState.Error) {
            loadCareItems()
        }
    }
    private var careItems by mutableStateOf(emptyList<CareItemResponse>())

    val recommendedCareItems: List<CareItemResponse>
        get() = careItems

    val visibleCareItems: List<CareItemResponse>
        get() = when (selectedCategory) {
            R.string.category_health -> careItems.filter { it.category == "health" }
            R.string.category_hygiene -> careItems.filter { it.category == "hygiene" }
            R.string.category_exercise -> careItems.filter { it.category == "exercise" }
            R.string.category_meal -> careItems.filter { it.category == "meal" }
            else -> careItems
        }

    fun findCareItem(id: Int): CareItemResponse? =
        careItems.firstOrNull { it.id == id }
    fun selectCategory(category: Int) {
        selectedCategory = category
    }

    fun getRecordById(recordId: Int) = repository.getRecordById(recordId)

    var editDraft by mutableStateOf<SavedCareRecord?>(null)
        private set

    var editBusy by mutableStateOf(false)
        private set

    var editFailed by mutableStateOf(false)
        private set

    fun beginEdit() {
        editDraft = null
        editFailed = false
    }

    fun changeCompleted(record: SavedCareRecord, completed: Boolean) {
        editDraft = record.copy(isCompleted = completed)
    }

    fun changeMemo(record: SavedCareRecord, memo: String) {
        editDraft = record.copy(memo = memo)
    }

    fun saveCondition(title: String, memo: String, onSuccess: () -> Unit) {
        val record = SavedCareRecord(
            careItemId = -1,
            title = title,
            category = "condition",
            recordDate = recordsDateFormat.format(Date()),
            isCompleted = true,
            memo = memo
        )

        writeRecord(onSuccess) {
            repository.saveCareRecord(record)
        }
    }

    fun addCustomCare(
        title: String,
        category: String,
        memo: String,
        onSuccess: () -> Unit
    ) {
        if (title.isBlank() || category.isBlank()) return

        val record = SavedCareRecord(
            careItemId = 0,
            title = title.trim(),
            category = category,
            recordDate = todayDate(),
            isCompleted = false,
            memo = memo.trim()
        )

        writeRecord(onSuccess) {
            repository.saveCareRecord(record)
        }
    }

    fun saveEditedRecord(record: SavedCareRecord, onSuccess: () -> Unit) {
        writeRecord(onSuccess) { repository.updateCareRecord(record) }
    }

    fun deleteEditedRecord(record: SavedCareRecord, onSuccess: () -> Unit) {
        writeRecord(onSuccess) { repository.deleteCareRecord(record) }
    }

    private val personalMemoId = -2

    val personalMemo = repository.getRecordById(personalMemoId)

    fun todayDate(): String = recordsDateFormat.format(Date())

    fun getDailyCareItems(date: String) = repository.getDailyCareItems(date)

    fun savePersonalMemo(text: String, onSuccess: () -> Unit) {
        val record = SavedCareRecord(
            recordId = personalMemoId,
            careItemId = -2,
            title = "",
            category = "personal_memo",
            recordDate = "",
            memo = text.trim()
        )

        writeRecord(onSuccess) {
            repository.savePersonalMemo(record)
        }
    }

    private fun writeRecord(
        onSuccess: () -> Unit,
        operation: suspend () -> Unit
    ) {
        if (editBusy) return
        editBusy = true
        editFailed = false

        viewModelScope.launch {
            try {
                operation()
                onSuccess()
            } catch (e: SQLiteException) {
                Log.e("CareDatabase", "돌봄 기록 변경 실패", e)
                editFailed = true
            } finally {
                editBusy = false
            }
        }
    }
}

data class CareItem(
    val titleRes: Int,
    val categoryRes: Int,
    val descriptionRes: Int,
    val frequencyRes: Int
)

enum class CareLoadState {
    Loading, Success, Error
}

data class CareRecordsUiState(
    val date: String,
    val records: List<SavedCareRecord>
)
