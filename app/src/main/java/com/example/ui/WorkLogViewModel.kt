package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.WorkDatabase
import com.example.data.WorkLog
import com.example.data.WorkLogRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class WorkLogViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: WorkLogRepository

    init {
        val database = WorkDatabase.getDatabase(application)
        repository = WorkLogRepository(database.workLogDao())
    }

    private val _selectedDate = MutableStateFlow<LocalDate>(LocalDate.now())
    val selectedDate: StateFlow<LocalDate> = _selectedDate.asStateFlow()

    val allWorkLogs: StateFlow<List<WorkLog>> = repository.allWorkLogs
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val activeWorkLog: StateFlow<WorkLog> = combine(_selectedDate, repository.allWorkLogs) { date, logs ->
        logs.find { it.dateString == date.toString() } ?: WorkLog(dateString = date.toString())
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WorkLog(dateString = LocalDate.now().toString())
    )

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
    }

    fun navigateToPreviousDay() {
        _selectedDate.value = _selectedDate.value.minusDays(1)
    }

    fun navigateToNextDay() {
        _selectedDate.value = _selectedDate.value.plusDays(1)
    }

    fun selectToToday() {
        _selectedDate.value = LocalDate.now()
    }

    fun punchAmIn() {
        val nowTimeStr = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))
        updateAmIn(nowTimeStr)
    }

    fun punchAmOut() {
        val nowTimeStr = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))
        updateAmOut(nowTimeStr)
    }

    fun punchPmIn() {
        val nowTimeStr = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))
        updatePmIn(nowTimeStr)
    }

    fun punchPmOut() {
        val nowTimeStr = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))
        updatePmOut(nowTimeStr)
    }

    fun updateAmIn(time: String?) {
        viewModelScope.launch {
            val current = activeWorkLog.value
            repository.insertOrUpdate(current.copy(amIn = time))
        }
    }

    fun updateAmOut(time: String?) {
        viewModelScope.launch {
            val current = activeWorkLog.value
            repository.insertOrUpdate(current.copy(amOut = time))
        }
    }

    fun updatePmIn(time: String?) {
        viewModelScope.launch {
            val current = activeWorkLog.value
            repository.insertOrUpdate(current.copy(pmIn = time))
        }
    }

    fun updatePmOut(time: String?) {
        viewModelScope.launch {
            val current = activeWorkLog.value
            repository.insertOrUpdate(current.copy(pmOut = time))
        }
    }

    fun updateNote(note: String) {
        viewModelScope.launch {
            val current = activeWorkLog.value
            repository.insertOrUpdate(current.copy(note = note.trim()))
        }
    }

    fun deleteLog(dateString: String) {
        viewModelScope.launch {
            repository.delete(dateString)
        }
    }

    fun clearTimes() {
        viewModelScope.launch {
            val dateStr = _selectedDate.value.toString()
            repository.delete(dateStr)
        }
    }
}
