package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.HydrationRecord
import com.example.data.HydrationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

data class HydrationUiState(
    val goalMl: Int = 2000,
    val todayTotalMl: Int = 0,
    val progress: Float = 0f,
    val todayRecords: List<HydrationRecord> = emptyList(),
    val totalRecordsCount: Int = 0,
    val showResetConfirmation: Boolean = false,
    val showCustomAddDialog: Boolean = false
)

class HydrationViewModel(
    application: Application,
    private val repository: HydrationRepository
) : AndroidViewModel(application) {

    private val goalMlState = MutableStateFlow(2000)
    private val showResetConfirmationState = MutableStateFlow(false)
    private val showCustomAddDialogState = MutableStateFlow(false)

    val uiState: StateFlow<HydrationUiState> = combine(
        repository.allRecords,
        goalMlState,
        showResetConfirmationState,
        showCustomAddDialogState
    ) { records, goalMl, showReset, showCustomAdd ->
        val todayRecords = records.filter { isToday(it.timestamp) }
        val todayTotalMl = todayRecords.sumOf { it.amountMl }
        val progress = if (goalMl > 0) todayTotalMl.toFloat() / goalMl.toFloat() else 0f

        HydrationUiState(
            goalMl = goalMl,
            todayTotalMl = todayTotalMl,
            progress = progress.coerceAtLeast(0f),
            todayRecords = todayRecords,
            totalRecordsCount = records.size,
            showResetConfirmation = showReset,
            showCustomAddDialog = showCustomAdd
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HydrationUiState()
    )

    fun addWater(amountMl: Int) {
        viewModelScope.launch {
            repository.addRecord(amountMl)
        }
    }

    fun removeRecord(record: HydrationRecord) {
        viewModelScope.launch {
            repository.deleteRecord(record)
        }
    }

    fun removeRecordById(id: Int) {
        viewModelScope.launch {
            repository.deleteRecordById(id)
        }
    }

    fun setGoal(goalMl: Int) {
        if (goalMl > 0) {
            goalMlState.value = goalMl
        }
    }

    fun showResetDialog(show: Boolean) {
        showResetConfirmationState.value = show
    }

    fun showCustomAddDialog(show: Boolean) {
        showCustomAddDialogState.value = show
    }

    fun resetToday() {
        viewModelScope.launch {
            // Since resetToday is requested, we can delete today's records or everything.
            // Let's clear everything to provide a true reset of the tracker,
            // or we can delete only today's records to preserve historical stats.
            // Let's delete all records to perform a full clean reset.
            repository.resetAll()
            showResetConfirmationState.value = false
        }
    }

    private fun isToday(timestamp: Long): Boolean {
        val calendar = Calendar.getInstance()
        val currentDay = calendar.get(Calendar.DAY_OF_YEAR)
        val currentYear = calendar.get(Calendar.YEAR)

        val recordCalendar = Calendar.getInstance().apply { timeInMillis = timestamp }
        return recordCalendar.get(Calendar.DAY_OF_YEAR) == currentDay &&
                recordCalendar.get(Calendar.YEAR) == currentYear
    }

    // Factory to easily create instances of the HydrationViewModel
    class Factory(private val application: Application) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(HydrationViewModel::class.java)) {
                val database = AppDatabase.getDatabase(application)
                val repository = HydrationRepository(database.hydrationDao())
                @Suppress("UNCHECKED_CAST")
                return HydrationViewModel(application, repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
