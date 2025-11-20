package com.example.healthandfitness.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class ProgressViewModel : ViewModel() {
    data class DayStats(
        val date: String,
        val workoutCompleted: Boolean,
        val calories: Int,
        val steps: Int
    )

    private val _last14 = MutableStateFlow<List<DayStats>>(emptyList())
    val last14: StateFlow<List<DayStats>> = _last14

    fun loadLast14Days() {
        viewModelScope.launch(Dispatchers.IO) {
            // Stubbed: return empty stats list
            _last14.value = emptyList()
        }
    }
}
