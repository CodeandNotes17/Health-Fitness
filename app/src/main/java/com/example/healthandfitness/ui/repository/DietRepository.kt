package com.example.healthandfitness.ui.repository

import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DietRepository(
    private val db: FirebaseFirestore = Firebase.firestore,
    private val settingsRepo: SettingsRepository = SettingsRepository()
) {
    private fun uid(): String? = Firebase.auth.currentUser?.uid
    private fun today(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun targetsDoc(uid: String, date: String) : com.google.firebase.firestore.DocumentReference {
        val users = db.collection("users")
        val userDoc = users.document(uid)
        val dietDoc = userDoc.collection("diet").document("root")
        val targets = dietDoc.collection("targets")
        val daily = targets.document("daily")
        val days = daily.collection("days")
        return days.document(date)
    }
    private fun logsDoc(uid: String, date: String) : com.google.firebase.firestore.DocumentReference {
        val users = db.collection("users")
        val userDoc = users.document(uid)
        val dietDoc = userDoc.collection("diet").document("root")
        val logs = dietDoc.collection("logs")
        return logs.document(date)
    }

    suspend fun getTodayTargets(): Map<String, Any>? {
        val u = uid() ?: return null
        val snap = targetsDoc(u, today()).get().await()
        if (!snap.exists()) return null
        val map = hashMapOf<String, Any>()
        snap.get("calorieTarget")?.let { map["calorieTarget"] = it }
        snap.get("carbsPercent")?.let { map["carbsPercent"] = it }
        snap.get("proteinPercent")?.let { map["proteinPercent"] = it }
        snap.get("fatPercent")?.let { map["fatPercent"] = it }
        snap.get("waterLitersPerDay")?.let { map["waterLitersPerDay"] = it }
        snap.get("date")?.let { map["date"] = it }
        return map
    }

    suspend fun ensureTodayTargets(): Map<String, Any> {
        val u = uid() ?: throw IllegalStateException("No auth user")
        val ref = targetsDoc(u, today())
        val snap = ref.get().await()
        if (snap.exists()) {
            val map = hashMapOf<String, Any>()
            snap.get("calorieTarget")?.let { map["calorieTarget"] = it }
            snap.get("carbsPercent")?.let { map["carbsPercent"] = it }
            snap.get("proteinPercent")?.let { map["proteinPercent"] = it }
            snap.get("fatPercent")?.let { map["fatPercent"] = it }
            snap.get("waterLitersPerDay")?.let { map["waterLitersPerDay"] = it }
            snap.get("date")?.let { map["date"] = it }
            return map
        }
        val goals = try { settingsRepo.getGoals() } catch (_: Exception) { null }
        val calTarget = goals?.dailyCalories ?: 2000
        val carbs = goals?.carbsPercent ?: 40
        val protein = goals?.proteinPercent ?: 30
        val fat = goals?.fatPercent ?: 30
        val water = goals?.waterLitersPerDay ?: 2f
        val map = mapOf(
            "calorieTarget" to calTarget,
            "carbsPercent" to carbs,
            "proteinPercent" to protein,
            "fatPercent" to fat,
            "waterLitersPerDay" to water,
            "date" to today()
        )
        ref.set(map).await()
        return map
    }

    suspend fun getTodayLogs(): Map<String, Any>? {
        val u = uid() ?: return null
        val snap = logsDoc(u, today()).get().await()
        if (!snap.exists()) return null
        val map = hashMapOf<String, Any>()
        snap.get("waterLiters")?.let { map["waterLiters"] = it }
        val totals = snap.get("totals") as? Map<*, *>
        if (totals != null) map["totals"] = totals
        val meals = snap.get("meals") as? Map<*, *>
        if (meals != null) map["meals"] = meals as Map<String, Any>
        return map
    }

    suspend fun addMealItem(meal: String, item: Map<String, Any?>) {
        val u = uid() ?: return
        val ref = logsDoc(u, today())
        val snap = ref.get().await()
        val existing = (snap.get("meals") as? Map<String, List<Map<String, Any?>>>) ?: emptyMap()
        val meals: MutableMap<String, MutableList<Map<String, Any?>>> = existing
            .mapValues { (_, v) -> v.toMutableList() }
            .toMutableMap()
        val list = meals.getOrPut(meal) { mutableListOf() }
        list.add(item)
        ref.set(mapOf(
            "meals" to meals,
        ), com.google.firebase.firestore.SetOptions.merge()).await()
        updateTotals()
    }

    @Suppress("UNCHECKED_CAST")
    suspend fun updateTotals() {
        val u = uid() ?: return
        val ref = logsDoc(u, today())
        val snap = ref.get().await()
        val meals = (snap.get("meals") as? Map<String, List<Map<String, Any?>>> ) ?: emptyMap()
        var calories = 0
        var carbs = 0
        var protein = 0
        var fat = 0
        meals.values.flatten().forEach { m ->
            calories += (m["calories"] as? Number)?.toInt() ?: 0
            carbs += (m["carbs"] as? Number)?.toInt() ?: 0
            protein += (m["protein"] as? Number)?.toInt() ?: 0
            fat += (m["fat"] as? Number)?.toInt() ?: 0
        }
        ref.set(mapOf("totals" to mapOf(
            "calories" to calories,
            "carbs" to carbs,
            "protein" to protein,
            "fat" to fat
        )), com.google.firebase.firestore.SetOptions.merge()).await()
    }

    suspend fun addWaterLiters(amount: Float) {
        val u = uid() ?: return
        val ref = logsDoc(u, today())
        // increment field; create doc if missing
        ref.set(mapOf("waterLiters" to FieldValue.increment(amount.toDouble())), com.google.firebase.firestore.SetOptions.merge()).await()
    }
}
