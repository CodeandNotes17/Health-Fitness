package com.example.healthandfitness.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthandfitness.ui.repository.DietRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class DietViewModel(
    private val repo: DietRepository = DietRepository()
) : ViewModel() {
    private val _targets = MutableStateFlow<Map<String, Any>?>(null)
    val targets: StateFlow<Map<String, Any>?> = _targets

    private val _logs = MutableStateFlow<Map<String, Any>?>(null)
    val logs: StateFlow<Map<String, Any>?> = _logs

    fun loadToday() {
        viewModelScope.launch {
            try {
                repo.ensureTodayTargets()
                _targets.value = repo.getTodayTargets()
                _logs.value = repo.getTodayLogs()
            } catch (_: Exception) {
                _targets.value = null
                _logs.value = null
            }
        }
    }

    fun addMeal(mealName: String, calories: Int, carbs: Int, protein: Int, fat: Int, onDone: (Boolean, String?) -> Unit = {_,_->}) {
        viewModelScope.launch {
            try {
                val item = mapOf(
                    "name" to "Custom",
                    "calories" to calories,
                    "carbs" to carbs,
                    "protein" to protein,
                    "fat" to fat
                )
                repo.addMealItem(mealName, item)
                _logs.value = repo.getTodayLogs()
                onDone(true, null)
            } catch (e: Exception) {
                onDone(false, e.message)
            }
        }
    }

    fun addWaterLiters(amount: Float, onDone: (Boolean, String?) -> Unit = {_,_->}) {
        viewModelScope.launch {
            try {
                repo.addWaterLiters(amount)
                _logs.value = repo.getTodayLogs()
                onDone(true, null)
            } catch (e: Exception) {
                onDone(false, e.message)
            }
        }
    }
}
