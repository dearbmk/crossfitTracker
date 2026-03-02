package com.crossfit.tracker.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.crossfit.tracker.data.db.AppDatabase
import com.crossfit.tracker.data.model.WodEntry
import com.crossfit.tracker.data.model.WodType
import com.crossfit.tracker.data.repository.WodRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class WodViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: WodRepository

    val allWods: StateFlow<List<WodEntry>>
    val todayWods: StateFlow<List<WodEntry>>

    private val _saveSuccess = MutableStateFlow<Boolean?>(null)
    val saveSuccess: StateFlow<Boolean?> = _saveSuccess

    init {
        val db = AppDatabase.getDatabase(application)
        repository = WodRepository(db.wodDao())

        allWods = repository.getAllWods()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        todayWods = repository.getTodayWods()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    fun insertWod(
        wodName: String,
        wodType: WodType,
        description: String,
        timeSeconds: Int?,
        rounds: Int?,
        reps: Int?,
        notes: String
    ) {
        viewModelScope.launch {
            val wod = WodEntry(
                wodName = wodName,
                wodType = wodType.name,
                description = description,
                timeSeconds = timeSeconds,
                rounds = rounds,
                reps = reps,
                notes = notes
            )
            repository.insertWod(wod)
            _saveSuccess.value = true
        }
    }

    fun deleteWod(wod: WodEntry) {
        viewModelScope.launch { repository.deleteWod(wod) }
    }

    fun clearSaveSuccess() {
        _saveSuccess.value = null
    }

    fun formatTime(totalSeconds: Int): String {
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        return if (hours > 0) {
            "%d:%02d:%02d".format(hours, minutes, seconds)
        } else {
            "%d:%02d".format(minutes, seconds)
        }
    }
}
