package com.crossfit.tracker.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.crossfit.tracker.data.db.AppDatabase
import com.crossfit.tracker.data.model.PersonalRecord
import com.crossfit.tracker.data.repository.PrRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PrViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: PrRepository

    val allPrs: StateFlow<List<PersonalRecord>>
    val distinctExercises: StateFlow<List<String>>

    private val _saveSuccess = MutableStateFlow<Boolean?>(null)
    val saveSuccess: StateFlow<Boolean?> = _saveSuccess

    init {
        val db = AppDatabase.getDatabase(application)
        repository = PrRepository(db.prDao())

        allPrs = repository.getAllPrs()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        distinctExercises = repository.getDistinctExercises()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    fun insertPr(
        exerciseName: String,
        weight: Float,
        reps: Int,
        notes: String
    ) {
        viewModelScope.launch {
            val pr = PersonalRecord(
                exerciseName = exerciseName,
                weight = weight,
                reps = reps,
                notes = notes
            )
            repository.insertPr(pr)
            _saveSuccess.value = true
        }
    }

    fun deletePr(pr: PersonalRecord) {
        viewModelScope.launch { repository.deletePr(pr) }
    }

    fun clearSaveSuccess() {
        _saveSuccess.value = null
    }

    fun getPrsByExercise(name: String) =
        repository.getPrsByExercise(name)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}
