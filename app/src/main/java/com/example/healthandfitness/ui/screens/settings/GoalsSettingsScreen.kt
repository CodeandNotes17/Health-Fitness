package com.example.healthandfitness.ui.screens.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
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
import com.example.healthandfitness.ui.model.GoalsSettings
import com.example.healthandfitness.ui.theme.HealthAndFitnessTheme
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.healthandfitness.ui.viewmodel.SettingsViewModel

@Composable
fun GoalsSettingsScreen(onSave: (GoalsSettings) -> Unit = {}, modifier: Modifier = Modifier) {
    val settingsViewModel: SettingsViewModel = viewModel()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val goalTypes = listOf("Lose", "Gain", "Maintain")
    val goalType = remember { mutableStateOf(goalTypes.last()) }
    val goalExpanded = remember { mutableStateOf(false) }

    val targetWeight = remember { mutableStateOf("") }
    val timelineWeeks = remember { mutableStateOf("") }

    val stepsPerDay = remember { mutableStateOf("10000") }
    val activeMinutes = remember { mutableStateOf("30") }
    val workoutsPerWeek = remember { mutableStateOf("4") }

    val dailyCalories = remember { mutableStateOf("") }
    val carbs = remember { mutableStateOf(40) }
    val protein = remember { mutableStateOf(30) }
    val fat = remember { mutableStateOf(30) }
    val waterLiters = remember { mutableStateOf("2.0") }

    LaunchedEffect(Unit) {
        settingsViewModel.loadGoals { data ->
            if (data != null) {
                goalType.value = data.goalType
                targetWeight.value = data.targetWeightKg?.toString() ?: ""
                timelineWeeks.value = data.timelineWeeks?.toString() ?: ""
                stepsPerDay.value = data.stepsPerDay.toString()
                activeMinutes.value = data.activeMinutesPerDay.toString()
                workoutsPerWeek.value = data.workoutsPerWeek.toString()
                dailyCalories.value = data.dailyCalories?.toString() ?: ""
                carbs.value = data.carbsPercent
                protein.value = data.proteinPercent
                fat.value = data.fatPercent
                waterLiters.value = data.waterLitersPerDay.toString()
            } else {
                scope.launch { snackbarHostState.showSnackbar("Couldn't load goals") }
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
            title = "Goals",
            subtitle = "Define targets for weight, activity and nutrition",
            imageRes = R.drawable.ic_settings
        )
        Spacer(Modifier.height(8.dp))
        // Goal type dropdown
        Box(modifier = Modifier.fillMaxWidth(0.92f)) {
            OutlinedTextField(
                value = goalType.value,
                onValueChange = {},
                readOnly = true,
                label = { Text("Goal Type") },
                trailingIcon = { IconButton(onClick = { goalExpanded.value = !goalExpanded.value }) { Icon(Icons.Filled.ArrowDropDown, null) } },
                modifier = Modifier.fillMaxWidth()
            )
            DropdownMenu(expanded = goalExpanded.value, onDismissRequest = { goalExpanded.value = false }) {
                goalTypes.forEach { t -> DropdownMenuItem(text = { Text(t) }, onClick = { goalType.value = t; goalExpanded.value = false }) }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(0.92f)) {
            OutlinedTextField(value = targetWeight.value, onValueChange = { targetWeight.value = it.filter { c -> c.isDigit() || c=='.' } }, label = { Text("Target Weight (kg)") }, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(12.dp))
            OutlinedTextField(value = timelineWeeks.value, onValueChange = { timelineWeeks.value = it.filter { c -> c.isDigit() } }, label = { Text("Timeline (weeks)") }, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        // Activity goals
        Row(modifier = Modifier.fillMaxWidth(0.92f)) {
            OutlinedTextField(value = stepsPerDay.value, onValueChange = { stepsPerDay.value = it.filter { c -> c.isDigit() } }, label = { Text("Steps / day") }, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(12.dp))
            OutlinedTextField(value = activeMinutes.value, onValueChange = { activeMinutes.value = it.filter { c -> c.isDigit() } }, label = { Text("Active minutes / day") }, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = workoutsPerWeek.value, onValueChange = { workoutsPerWeek.value = it.filter { c -> c.isDigit() } }, label = { Text("Workouts / week") }, modifier = Modifier.fillMaxWidth(0.92f))
        Spacer(Modifier.height(12.dp))
        // Nutrition goals
        OutlinedTextField(value = dailyCalories.value, onValueChange = { dailyCalories.value = it.filter { c -> c.isDigit() } }, label = { Text("Daily Calories (kcal)") }, modifier = Modifier.fillMaxWidth(0.92f))
        Spacer(Modifier.height(8.dp))
        Text("Macro Distribution", style = MaterialTheme.typography.titleMedium, modifier = Modifier.fillMaxWidth(0.92f))
        Spacer(Modifier.height(6.dp))
        Column(modifier = Modifier.fillMaxWidth(0.92f)) {
            Text("Carbs: ${carbs.value}%")
            Slider(value = carbs.value / 100f, onValueChange = { carbs.value = (it*100).toInt() })
            Text("Protein: ${protein.value}%")
            Slider(value = protein.value / 100f, onValueChange = { protein.value = (it*100).toInt() })
            Text("Fat: ${fat.value}%")
            Slider(value = fat.value / 100f, onValueChange = { fat.value = (it*100).toInt() })
            val sum = carbs.value + protein.value + fat.value
            val valid = sum == 100
            Text("Total: ${sum}%" + if (!valid) " (must be 100%)" else "")
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = waterLiters.value, onValueChange = { waterLiters.value = it.filter { c -> c.isDigit() || c=='.' } }, label = { Text("Water (L/day)") }, modifier = Modifier.fillMaxWidth(0.92f))
        Spacer(Modifier.height(16.dp))
        Button(onClick = {
            val goals = GoalsSettings(
                goalType = goalType.value,
                targetWeightKg = targetWeight.value.toFloatOrNull(),
                timelineWeeks = timelineWeeks.value.toIntOrNull(),
                stepsPerDay = stepsPerDay.value.toIntOrNull() ?: 10000,
                activeMinutesPerDay = activeMinutes.value.toIntOrNull() ?: 30,
                workoutsPerWeek = workoutsPerWeek.value.toIntOrNull() ?: 4,
                dailyCalories = dailyCalories.value.toIntOrNull(),
                carbsPercent = carbs.value,
                proteinPercent = protein.value,
                fatPercent = fat.value,
                waterLitersPerDay = waterLiters.value.toFloatOrNull() ?: 2f
            )
            onSave(goals)
            if ((carbs.value + protein.value + fat.value) != 100) {
                scope.launch { snackbarHostState.showSnackbar("Macros must total 100%") }
            } else {
                settingsViewModel.saveGoals(goals) { ok, err ->
                    scope.launch { snackbarHostState.showSnackbar(if (ok) "Goals saved" else (err ?: "Save failed")) }
                }
            }
        }, enabled = (carbs.value + protein.value + fat.value) == 100) { Text("Save") }
        Spacer(Modifier.height(12.dp))
    }
}

@Preview(showBackground = true)
@Composable
private fun GoalsPreview() { HealthAndFitnessTheme { GoalsSettingsScreen() } }
