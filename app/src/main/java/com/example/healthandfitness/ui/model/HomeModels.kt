package com.example.healthandfitness.ui.model

data class TodaySummary(
    val date: String = "",
    val workoutPlanned: Boolean = false,
    val workoutCompleted: Boolean = false,
    val workoutType: String = "",
    val caloriesTarget: Int? = null,
    val caloriesConsumed: Int = 0,
    val carbsPercent: Int? = null,
    val proteinPercent: Int? = null,
    val fatPercent: Int? = null,
    val carbsConsumedG: Int = 0,
    val proteinConsumedG: Int = 0,
    val fatConsumedG: Int = 0,
    val steps: Int = 0,
    val activeMinutes: Int = 0,
    val waterTargetLiters: Float? = null,
    val waterConsumedLiters: Float = 0f,
)
