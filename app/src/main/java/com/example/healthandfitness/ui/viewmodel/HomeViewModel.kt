package com.example.healthandfitness.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthandfitness.ui.model.TodaySummary
import com.example.healthandfitness.ui.repository.UserDataRepository
import com.example.healthandfitness.ui.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HomeViewModel(
    private val repo: UserDataRepository = UserDataRepository()
) : ViewModel() {
    private val _today = MutableStateFlow<TodaySummary?>(null)
    val today: StateFlow<TodaySummary?> = _today
    private var listenersStarted = false

    private fun today(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun loadToday() {
        viewModelScope.launch {
            try {
                ensureBackfill()
                val workout = repo.getTodayWorkoutSession()
                val dietT = repo.getTodayDietTargets()
                val dietL = repo.getTodayDietLogs()
                val activity = repo.getTodayActivity()

                val summary = TodaySummary(
                    date = today(),
                    workoutPlanned = workout != null,
                    workoutCompleted = (workout?.get("status") == "completed"),
                    workoutType = (workout?.get("type") as? String ?: ""),
                    caloriesTarget = (dietT?.get("calorieTarget") as? Number)?.toInt(),
                    caloriesConsumed = (dietL?.get("totals") as? Map<*, *>)?.get("calories")?.let { (it as Number).toInt() } ?: 0,
                    carbsPercent = (dietT?.get("carbsPercent") as? Number)?.toInt(),
                    proteinPercent = (dietT?.get("proteinPercent") as? Number)?.toInt(),
                    fatPercent = (dietT?.get("fatPercent") as? Number)?.toInt(),
                    carbsConsumedG = (dietL?.get("totals") as? Map<*, *>)?.get("carbs")?.let { (it as Number).toInt() } ?: 0,
                    proteinConsumedG = (dietL?.get("totals") as? Map<*, *>)?.get("protein")?.let { (it as Number).toInt() } ?: 0,
                    fatConsumedG = (dietL?.get("totals") as? Map<*, *>)?.get("fat")?.let { (it as Number).toInt() } ?: 0,
                    steps = (activity?.get("steps") as? Number)?.toInt() ?: 0,
                    activeMinutes = (activity?.get("activeMinutes") as? Number)?.toInt() ?: 0,
                    waterTargetLiters = (dietT?.get("waterLitersPerDay") as? Number)?.toFloat(),
                    waterConsumedLiters = (dietL?.get("waterLiters") as? Number)?.toFloat() ?: 0f,
                )
                _today.value = summary
                if (!listenersStarted) startRealtime()
            } catch (_: Exception) {
                _today.value = null
            }
        }
    }

    private suspend fun ensureBackfill() {
        // No-op when Firebase is not configured
    }

    private fun startRealtime() {
        listenersStarted = true
    }

    override fun onCleared() {
        super.onCleared()
        listenersStarted = false
    }
}

