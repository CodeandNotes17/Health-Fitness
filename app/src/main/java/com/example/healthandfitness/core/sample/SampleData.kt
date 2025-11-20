package com.example.healthandfitness.core.sample

object SampleData {
    val goals = listOf(
        "Weight Loss",
        "Muscle Gain",
        "Endurance",
        "Flexibility"
    )

    val exerciseTypes = listOf(
        "Strength",
        "Cardio",
        "HIIT",
        "Yoga"
    )

    data class MealSummary(
        val name: String,
        val calories: Int,
        val protein: Int,
        val carbs: Int,
        val fats: Int
    )

    val todayMeals = listOf(
        MealSummary("Breakfast: Oats & Eggs", calories = 420, protein = 24, carbs = 48, fats = 12),
        MealSummary("Lunch: Grilled Chicken Bowl", calories = 650, protein = 42, carbs = 60, fats = 18),
        MealSummary("Dinner: Salmon & Veggies", calories = 560, protein = 36, carbs = 28, fats = 22)
    )

    data class ProgressStats(
        val steps: Int,
        val workouts: Int,
        val hours: Double
    )

    val todayProgress = ProgressStats(
        steps = 7520,
        workouts = 1,
        hours = 1.2
    )
}
