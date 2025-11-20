package com.example.healthandfitness.ui.repository

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Firestore interactions stubbed to ensure successful compilation without Firebase runtime
class WorkoutRepository {
    private fun today(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    suspend fun getTodaySession(): Map<String, Any>? {
        return null
    }

    suspend fun ensureTodaySession(template: Map<String, Any>): Map<String, Any> {
        return template
    }

    suspend fun updateSession(updates: Map<String, Any?>) {
        // no-op
    }

    suspend fun completeSession(metrics: Map<String, Any?> = emptyMap()) {
        // no-op
    }

    @Suppress("UNCHECKED_CAST")
    suspend fun updateExerciseAt(index: Int, newData: Map<String, Any?>) {
        // no-op
    }

    @Suppress("UNCHECKED_CAST")
    suspend fun addExercise(ex: Map<String, Any?>) {
        // no-op
    }

    @Suppress("UNCHECKED_CAST")
    suspend fun removeExerciseAt(index: Int) {
        // no-op
    }

    @Suppress("UNCHECKED_CAST")
    suspend fun moveExercise(fromIndex: Int, toIndex: Int) {
        // no-op
    }
}

