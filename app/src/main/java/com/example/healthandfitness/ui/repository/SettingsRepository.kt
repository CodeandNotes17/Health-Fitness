package com.example.healthandfitness.ui.repository

import com.example.healthandfitness.ui.model.GoalsSettings
import com.example.healthandfitness.ui.model.NotificationSettings
import com.example.healthandfitness.ui.model.ProfileSettings
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.firestore.ktx.toObject
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.tasks.await
import com.google.firebase.auth.FirebaseUser

class SettingsRepository {
    private val auth = Firebase.auth
    private val db = Firebase.firestore

    private fun userDoc() = auth.currentUser?.let { user ->
        db.collection("users").document(user.uid)
    }

    suspend fun saveProfile(profile: ProfileSettings) {
        val doc = userDoc() ?: throw IllegalStateException("No authenticated user")
        doc.collection("settings").document("profile").set(profile)
            .await()
    }

    suspend fun saveGoals(goals: GoalsSettings) {
        val doc = userDoc() ?: throw IllegalStateException("No authenticated user")
        doc.collection("settings").document("goals").set(goals)
            .await()
    }

    suspend fun saveNotifications(notif: NotificationSettings) {
        val doc = userDoc() ?: throw IllegalStateException("No authenticated user")
        doc.collection("settings").document("notifications").set(notif)
            .await()
    }

    suspend fun getProfile(): ProfileSettings? {
        val doc = userDoc() ?: throw IllegalStateException("No authenticated user")
        val snap = doc.collection("settings").document("profile").get().await()
        return snap.toObject(ProfileSettings::class.java)
    }

    suspend fun getGoals(): GoalsSettings? {
        val doc = userDoc() ?: throw IllegalStateException("No authenticated user")
        val snap = doc.collection("settings").document("goals").get().await()
        return snap.toObject(GoalsSettings::class.java)
    }

    suspend fun getNotifications(): NotificationSettings? {
        val doc = userDoc() ?: throw IllegalStateException("No authenticated user")
        val snap = doc.collection("settings").document("notifications").get().await()
        return snap.toObject(NotificationSettings::class.java)
    }

    // Create/merge a basic profile from FirebaseUser data
    suspend fun ensureProfileFromFirebaseUser(user: FirebaseUser) {
        val root = db.collection("users").document(user.uid)
        val ref = root.collection("settings").document("profile")
        val current = ref.get().await()
        val name = user.displayName ?: ""
        val email = user.email ?: ""
        val initial = ProfileSettings(
            name = name,
            email = email,
            age = null,
            gender = "",
            heightCm = null,
            weightKg = null,
            fitnessLevel = "Beginner",
            useImperial = false,
            distanceUnit = "km",
            caloriesUnit = "kcal",
            connectGoogleFit = false,
            connectWearable = false,
        )
        if (current.exists()) {
            // Merge only name/email-related fields if empty
            ref.set(initial, com.google.firebase.firestore.SetOptions.merge()).await()
        } else {
            ref.set(initial).await()
        }
    }
}
