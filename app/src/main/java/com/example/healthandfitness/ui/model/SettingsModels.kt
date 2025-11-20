package com.example.healthandfitness.ui.model

data class ProfileSettings(
    val name: String = "",
    val email: String = "",
    val age: Int? = null,
    val gender: String = "",
    val heightCm: Float? = null,
    val weightKg: Float? = null,
    val fitnessLevel: String = "Beginner",
    val useImperial: Boolean = false, // false: metric, true: imperial
    val distanceUnit: String = "km",
    val caloriesUnit: String = "kcal",
    val connectGoogleFit: Boolean = false,
    val connectWearable: Boolean = false,
)

data class GoalsSettings(
    val goalType: String = "Maintain", // Lose / Gain / Maintain
    val targetWeightKg: Float? = null,
    val timelineWeeks: Int? = null,
    val stepsPerDay: Int = 10000,
    val activeMinutesPerDay: Int = 30,
    val workoutsPerWeek: Int = 4,
    val dailyCalories: Int? = null,
    val carbsPercent: Int = 40,
    val proteinPercent: Int = 30,
    val fatPercent: Int = 30,
    val waterLitersPerDay: Float = 2f,
)

data class NotificationSettings(
    val workoutReminderEnabled: Boolean = true,
    val workoutReminderTime: String = "07:00",
    val mealReminders: Set<String> = setOf("Breakfast", "Lunch", "Dinner"),
    val waterReminderEnabled: Boolean = true,
    val weeklySummaryEnabled: Boolean = true,
    val milestoneAlertsEnabled: Boolean = true,
    val motivationalMessagesEnabled: Boolean = false,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
)

data class PrivacySettings(
    val shareWithGoogleFit: Boolean = false,
    val shareWithAppleHealth: Boolean = false,
    val locationPermission: Boolean = false,
    val cameraPermission: Boolean = false,
)
