package com.example.myapplication.ui.screens

import android.database.sqlite.SQLiteException
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.SavedStateHandleSaveableApi
import androidx.lifecycle.viewmodel.compose.saveable
import com.example.final_2415860.data.CareRepository
import com.example.final_2415860.data.SavedCareRecord
import com.example.final_2415860.network.CareItemResponse
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(SavedStateHandleSaveableApi::class)
class HomeViewModel(
    private val repository: CareRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    var careLoadState by mutableStateOf(CareLoadState.Loading)
        private set

    var recommendedCareItems by mutableStateOf(emptyList<CareItemResponse>())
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

    // 돌봄 추가 화면
    var addTitle by savedStateHandle.saveable { mutableStateOf("") }
        private set

    var addCategory by savedStateHandle.saveable { mutableStateOf("") }
        private set

    var addMemo by savedStateHandle.saveable { mutableStateOf("") }
        private set

    var showRecommendations by savedStateHandle.saveable { mutableStateOf(false) }
        private set

    // 컨디션 기록 화면
    var conditionAppetite by savedStateHandle.saveable { mutableStateOf("") }
        private set

    var conditionEnergy by savedStateHandle.saveable { mutableStateOf("") }
        private set

    var conditionNote by savedStateHandle.saveable { mutableStateOf("") }
        private set

    // 기존 기록 수정 및 저장 상태
    var editDraft by mutableStateOf<SavedCareRecord?>(null)
        private set

    var editBusy by mutableStateOf(false)
        private set

    var editFailed by mutableStateOf(false)
        private set

    private val personalMemoId = -2
    val personalMemo = repository.getRecordById(personalMemoId)

    init {
        loadCareItems()
    }

    private fun loadCareItems() {
        careLoadState = CareLoadState.Loading

        viewModelScope.launch {
            try {
                recommendedCareItems = repository.getCareItems()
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

    fun todayDate(): String = recordsDateFormat.format(Date())

    fun moveRecordDate(days: Int) {
        recordsCalendar.add(Calendar.DAY_OF_MONTH, days)
        selectedDate.value = recordsDateFormat.format(recordsCalendar.time)
    }

    fun selectToday() {
        recordsCalendar.timeInMillis = System.currentTimeMillis()
        selectedDate.value = recordsDateFormat.format(recordsCalendar.time)
    }

    fun getDailyCareItems(date: String) = repository.getDailyCareItems(date)

    fun getRecordById(recordId: Int) = repository.getRecordById(recordId)

    fun beginAddCare() {
        editFailed = false
        addTitle = ""
        addCategory = ""
        addMemo = ""
        showRecommendations = false
    }

    fun changeAddTitle(value: String) {
        addTitle = value
    }

    fun changeAddCategory(value: String) {
        addCategory = value
    }

    fun changeAddMemo(value: String) {
        addMemo = value
    }

    fun changeShowRecommendations(value: Boolean) {
        showRecommendations = value
    }

    fun addCustomCare(onSuccess: () -> Unit) {
        if (addTitle.isBlank() || addCategory.isBlank()) return

        val record = SavedCareRecord(
            careItemId = 0,
            title = addTitle.trim(),
            category = addCategory,
            recordDate = todayDate(),
            isCompleted = false,
            memo = addMemo.trim()
        )

        writeRecord(onSuccess) {
            repository.saveCareRecord(record)
        }
    }

    fun beginCondition() {
        editFailed = false
        conditionAppetite = ""
        conditionEnergy = ""
        conditionNote = ""
    }

    fun changeConditionAppetite(value: String) {
        conditionAppetite = value
    }

    fun changeConditionEnergy(value: String) {
        conditionEnergy = value
    }

    fun changeConditionNote(value: String) {
        conditionNote = value
    }

    fun saveCondition(title: String, memo: String, onSuccess: () -> Unit) {
        val record = SavedCareRecord(
            careItemId = -1,
            title = title,
            category = "condition",
            recordDate = todayDate(),
            isCompleted = true,
            memo = memo
        )

        writeRecord(onSuccess) {
            repository.saveCareRecord(record)
        }
    }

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

    fun saveEditedRecord(record: SavedCareRecord, onSuccess: () -> Unit) {
        writeRecord(onSuccess) {
            repository.updateCareRecord(record)
        }
    }

    fun deleteEditedRecord(record: SavedCareRecord, onSuccess: () -> Unit) {
        writeRecord(onSuccess) {
            repository.deleteCareRecord(record)
        }
    }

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

enum class CareLoadState {
    Loading, Success, Error
}

data class CareRecordsUiState(
    val date: String,
    val records: List<SavedCareRecord>
)
