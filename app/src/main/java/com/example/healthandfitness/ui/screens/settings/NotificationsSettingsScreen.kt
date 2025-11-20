package com.example.healthandfitness.ui.screens.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.healthandfitness.R
import com.example.healthandfitness.ui.components.SectionHeader
import com.example.healthandfitness.ui.model.NotificationSettings
import com.example.healthandfitness.ui.theme.HealthAndFitnessTheme
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.healthandfitness.ui.viewmodel.SettingsViewModel

@Composable
fun NotificationsSettingsScreen(onSave: (NotificationSettings) -> Unit = {}, modifier: Modifier = Modifier) {
    val settingsViewModel: SettingsViewModel = viewModel()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val workoutEnabled = remember { mutableStateOf(true) }
    val workoutTime = remember { mutableStateOf("07:00") }
    val mealBreakfast = remember { mutableStateOf(true) }
    val mealLunch = remember { mutableStateOf(true) }
    val mealDinner = remember { mutableStateOf(true) }
    val waterEnabled = remember { mutableStateOf(true) }
    val weeklySummary = remember { mutableStateOf(true) }
    val milestoneAlerts = remember { mutableStateOf(true) }
    val motivational = remember { mutableStateOf(false) }
    val soundEnabled = remember { mutableStateOf(true) }
    val vibrationEnabled = remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        settingsViewModel.loadNotifications { data ->
            if (data != null) {
                workoutEnabled.value = data.workoutReminderEnabled
                workoutTime.value = data.workoutReminderTime
                mealBreakfast.value = data.mealReminders.contains("Breakfast")
                mealLunch.value = data.mealReminders.contains("Lunch")
                mealDinner.value = data.mealReminders.contains("Dinner")
                waterEnabled.value = data.waterReminderEnabled
                weeklySummary.value = data.weeklySummaryEnabled
                milestoneAlerts.value = data.milestoneAlertsEnabled
                motivational.value = data.motivationalMessagesEnabled
                soundEnabled.value = data.soundEnabled
                vibrationEnabled.value = data.vibrationEnabled
            } else {
                scope.launch { snackbarHostState.showSnackbar("Couldn't load notifications") }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SnackbarHost(hostState = snackbarHostState)
        SectionHeader(
            title = "Notifications",
            subtitle = "Control reminders and alerts",
            imageRes = R.drawable.ic_settings
        )
        Spacer(Modifier.height(8.dp))
        // Workout reminder
        Row(Modifier.fillMaxWidth(0.92f), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = workoutEnabled.value, onCheckedChange = { workoutEnabled.value = it })
            Text("Workout reminder", modifier = Modifier.padding(start = 8.dp))
        }
        OutlinedTextField(value = workoutTime.value, onValueChange = { workoutTime.value = it }, label = { Text("Workout time (HH:MM)") }, modifier = Modifier.fillMaxWidth(0.92f))
        Spacer(Modifier.height(8.dp))
        // Meal reminders
        Text("Meal reminders", style = MaterialTheme.typography.titleMedium, modifier = Modifier.fillMaxWidth(0.92f))
        Row(Modifier.fillMaxWidth(0.92f), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = mealBreakfast.value, onCheckedChange = { mealBreakfast.value = it })
            Text("Breakfast", modifier = Modifier.padding(start = 8.dp))
        }
        Row(Modifier.fillMaxWidth(0.92f), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = mealLunch.value, onCheckedChange = { mealLunch.value = it })
            Text("Lunch", modifier = Modifier.padding(start = 8.dp))
        }
        Row(Modifier.fillMaxWidth(0.92f), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = mealDinner.value, onCheckedChange = { mealDinner.value = it })
            Text("Dinner", modifier = Modifier.padding(start = 8.dp))
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(0.92f), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = waterEnabled.value, onCheckedChange = { waterEnabled.value = it })
            Text("Water reminders", modifier = Modifier.padding(start = 8.dp))
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(0.92f), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = weeklySummary.value, onCheckedChange = { weeklySummary.value = it })
            Text("Weekly summary", modifier = Modifier.padding(start = 8.dp))
        }
        Row(Modifier.fillMaxWidth(0.92f), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = milestoneAlerts.value, onCheckedChange = { milestoneAlerts.value = it })
            Text("Goal milestone alerts", modifier = Modifier.padding(start = 8.dp))
        }
        Row(Modifier.fillMaxWidth(0.92f), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = motivational.value, onCheckedChange = { motivational.value = it })
            Text("Motivational messages", modifier = Modifier.padding(start = 8.dp))
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(0.92f), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = soundEnabled.value, onCheckedChange = { soundEnabled.value = it })
            Text("Sound", modifier = Modifier.padding(start = 8.dp))
        }
        Row(Modifier.fillMaxWidth(0.92f), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = vibrationEnabled.value, onCheckedChange = { vibrationEnabled.value = it })
            Text("Vibration", modifier = Modifier.padding(start = 8.dp))
        }
        Spacer(Modifier.height(16.dp))
        Button(onClick = {
            val meals = buildSet<String> {
                if (mealBreakfast.value) add("Breakfast")
                if (mealLunch.value) add("Lunch")
                if (mealDinner.value) add("Dinner")
            }
            val settings = NotificationSettings(
                workoutReminderEnabled = workoutEnabled.value,
                workoutReminderTime = workoutTime.value,
                mealReminders = meals,
                waterReminderEnabled = waterEnabled.value,
                weeklySummaryEnabled = weeklySummary.value,
                milestoneAlertsEnabled = milestoneAlerts.value,
                motivationalMessagesEnabled = motivational.value,
                soundEnabled = soundEnabled.value,
                vibrationEnabled = vibrationEnabled.value
            )
            onSave(settings)
            settingsViewModel.saveNotifications(settings) { ok, err ->
                scope.launch { snackbarHostState.showSnackbar(if (ok) "Notifications saved" else (err ?: "Save failed")) }
            }
        }) { Text("Save") }
        Spacer(Modifier.height(12.dp))
    }
}

@Preview(showBackground = true)
@Composable
private fun NotificationsPreview() { HealthAndFitnessTheme { NotificationsSettingsScreen() } }
