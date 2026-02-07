package com.example.gymcustomaddon2.ui

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.gymcustomaddon2.data.ExerciseEntity
import com.example.gymcustomaddon2.repository.ExerciseRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ExerciseViewModel(private val repository: ExerciseRepository) : ViewModel() {

    // 1. Logic Tim kiem (Search)
    private val _searchText = MutableStateFlow("")
    val searchText = _searchText

    // Ket hop luong du lieu tu DB voi text tim kiem
    val exercises = _searchText.combine(repository.allExercises) { text, exercises ->
        if (text.isBlank()) {
            exercises
        } else {
            exercises.filter { it.name.contains(text, ignoreCase = true) }
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    fun onSearchTextChange(text: String) {
        _searchText.value = text
    }

    // 2. Logic them bai tap (Custom thu cong)
    fun addExercise(name: String, gifUrl: String = "") {
        if (name.isNotBlank()) {
            viewModelScope.launch {
                // Mac dinh set = 3, reps rong
                repository.addExercise(name)
            }
        }
    }

    // 3. Logic Update Sets/Reps (Luu ket qua tap)
    fun updateExerciseStats(item: ExerciseEntity, sets: Int, reps: String) {
        viewModelScope.launch {
            // Can viet them ham update trong Repository/Dao, o day minh gia lap
            // repository.update(item.copy(targetSets = sets, doneReps = reps))
        }
    }

    // 4. Logic Dong ho bam gio (Timer)
    var timerValue = mutableStateOf(0L) // Thoi gian tinh bang giay
    var isTimerRunning = mutableStateOf(false)
    private var timerJob: Job? = null

    fun toggleTimer() {
        if (isTimerRunning.value) {
            // Dung dem
            isTimerRunning.value = false
            timerJob?.cancel()
        } else {
            // Bat dau dem
            isTimerRunning.value = true
            timerJob = viewModelScope.launch {
                while (true) {
                    delay(1000L)
                    timerValue.value++
                }
            }
        }
    }

    fun resetTimer() {
        isTimerRunning.value = false
        timerJob?.cancel()
        timerValue.value = 0L
    }

    fun logWorkoutSet(exerciseId: Int, weight: String, reps: String) {
        val w = weight.toFloatOrNull()
        val r = reps.toIntOrNull()

        if (w != null && r != null) {
            viewModelScope.launch {
                repository.logSet(exerciseId, w, r)
            }
        }
    }
}

class ExerciseViewModelFactory(private val repository: ExerciseRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ExerciseViewModel(repository) as T
    }
}