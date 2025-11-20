package com.example.healthandfitness.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthandfitness.ui.repository.WorkoutRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class WorkoutViewModel(
    private val repo: WorkoutRepository = WorkoutRepository()
) : ViewModel() {
    private val _session = MutableStateFlow<Map<String, Any>?>(null)
    val session: StateFlow<Map<String, Any>?> = _session

    fun loadOrCreateToday() {
        viewModelScope.launch {
            val tmpl = mapOf(
                "type" to "Full Body",
                "status" to "planned",
                "exercises" to listOf(
                    mapOf("name" to "Bodyweight Squat", "sets" to 3, "reps" to 12),
                    mapOf("name" to "Push Up", "sets" to 3, "reps" to 10),
                    mapOf("name" to "Plank", "sets" to 3, "durationSec" to 45)
                )
            )
            val s = repo.ensureTodaySession(tmpl)
            _session.value = s
        }
    }

    fun refresh() { viewModelScope.launch { _session.value = repo.getTodaySession() } }

    fun updateExercise(index: Int, newData: Map<String, Any?>, onDone: (Boolean, String?) -> Unit = {_,_->}) {
        viewModelScope.launch {
            try {
                repo.updateExerciseAt(index, newData)
                refresh()
                onDone(true, null)
            } catch (e: Exception) {
                onDone(false, e.message)
            }
        }
    }

    fun complete(metrics: Map<String, Any?> = emptyMap(), onDone: (Boolean, String?) -> Unit = {_,_->}) {
        viewModelScope.launch {
            try {
                repo.completeSession(metrics)
                refresh()
                onDone(true, null)
            } catch (e: Exception) {
                onDone(false, e.message)
            }
        }
    }

    fun addExercise(exercise: Map<String, Any?>, onDone: (Boolean, String?) -> Unit = {_,_->}) {
        viewModelScope.launch {
            try {
                repo.addExercise(exercise)
                refresh()
                onDone(true, null)
            } catch (e: Exception) {
                onDone(false, e.message)
            }
        }
    }

    fun removeExercise(index: Int, onDone: (Boolean, String?) -> Unit = {_,_->}) {
        viewModelScope.launch {
            try {
                repo.removeExerciseAt(index)
                refresh()
                onDone(true, null)
            } catch (e: Exception) {
                onDone(false, e.message)
            }
        }
    }

    fun moveExercise(from: Int, to: Int, onDone: (Boolean, String?) -> Unit = {_,_->}) {
        viewModelScope.launch {
            try {
                repo.moveExercise(from, to)
                refresh()
                onDone(true, null)
            } catch (e: Exception) {
                onDone(false, e.message)
            }
        }
    }
}
