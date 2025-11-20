package com.example.healthandfitness.ui.screens.workout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.Card
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.healthandfitness.ui.theme.HealthAndFitnessTheme
import com.example.healthandfitness.ui.components.SectionHeader
import com.example.healthandfitness.R
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.healthandfitness.ui.viewmodel.WorkoutViewModel
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.launch
import androidx.compose.material3.AlertDialog

@Composable
fun SessionScreen(onComplete: () -> Unit, modifier: Modifier = Modifier) {
    val vm: WorkoutViewModel = viewModel()
    val session by vm.session.collectAsState(initial = null)
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) { vm.loadOrCreateToday() }
    val showAddDialog = remember { mutableStateOf(false) }
    val exName = remember { mutableStateOf("") }
    val setsIn = remember { mutableStateOf("") }
    val repsIn = remember { mutableStateOf("") }
    val durationIn = remember { mutableStateOf("") }

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp)
    ) {
        SnackbarHost(hostState = snackbarHostState)
        SectionHeader(
            title = "Workout session",
            subtitle = "Track sets, reps, rest",
            imageRes = R.drawable.ic_workout
        )
        Spacer(Modifier.height(8.dp))
        val exercises = (session?.get("exercises") as? List<Map<String, Any?>>).orEmpty()
        Row(modifier = Modifier.fillMaxWidth()) {
            Button(onClick = { showAddDialog.value = true }) { Text("Add Exercise") }
        }
        exercises.forEachIndexed { index, ex ->
            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                Column(Modifier.padding(12.dp)) {
                    Text((ex["name"] as? String) ?: "Exercise", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val sets = (ex["sets"] as? Number)?.toInt()
                        val reps = (ex["reps"] as? Number)?.toInt()
                        val duration = (ex["durationSec"] as? Number)?.toInt()
                        Text("Sets: ${sets ?: "-"}   Reps: ${reps ?: "-"}   Time: ${duration ?: "-"}s")
                    }
                    Spacer(Modifier.height(6.dp))
                    Row {
                        Button(onClick = {
                            val newReps = ((ex["reps"] as? Number)?.toInt() ?: 10) + 1
                            vm.updateExercise(index, mapOf("reps" to newReps)) { ok, err ->
                                scope.launch { snackbarHostState.showSnackbar(if (ok) "Updated" else (err ?: "Update failed")) }
                            }
                        }, modifier = Modifier.padding(end = 8.dp)) { Text("+1 Rep") }
                        Button(onClick = {
                            val newSets = ((ex["sets"] as? Number)?.toInt() ?: 3) + 1
                            vm.updateExercise(index, mapOf("sets" to newSets)) { ok, err ->
                                scope.launch { snackbarHostState.showSnackbar(if (ok) "Updated" else (err ?: "Update failed")) }
                            }
                        }, modifier = Modifier.padding(end = 8.dp)) { Text("+1 Set") }
                        Button(onClick = {
                            if (index > 0) {
                                vm.moveExercise(index, index - 1) { ok, err ->
                                    scope.launch { snackbarHostState.showSnackbar(if (ok) "Moved up" else (err ?: "Move failed")) }
                                }
                            }
                        }, modifier = Modifier.padding(end = 8.dp)) { Text("Up") }
                        Button(onClick = {
                            val last = exercises.lastIndex
                            if (index < last) {
                                vm.moveExercise(index, index + 1) { ok, err ->
                                    scope.launch { snackbarHostState.showSnackbar(if (ok) "Moved down" else (err ?: "Move failed")) }
                                }
                            }
                        }, modifier = Modifier.padding(end = 8.dp)) { Text("Down") }
                        Button(onClick = {
                            vm.removeExercise(index) { ok, err ->
                                scope.launch { snackbarHostState.showSnackbar(if (ok) "Removed" else (err ?: "Remove failed")) }
                            }
                        }) { Text("Remove") }
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Button(onClick = {
            vm.complete(onDone = { ok, err ->
                scope.launch {
                    snackbarHostState.showSnackbar(if (ok) "Session completed" else (err ?: "Failed"))
                    if (ok) onComplete()
                }
            })
        }, modifier = Modifier.padding(top = 16.dp)) { Text("Complete Session") }

        if (showAddDialog.value) {
            AlertDialog(
                onDismissRequest = { showAddDialog.value = false },
                confirmButton = {
                    Button(onClick = {
                        val name = exName.value.trim().ifEmpty { "Custom" }
                        val sets = setsIn.value.toIntOrNull()
                        val reps = repsIn.value.toIntOrNull()
                        val dur = durationIn.value.toIntOrNull()
                        val exMap = buildMap<String, Any> {
                            put("name", name)
                            sets?.let { put("sets", it) }
                            reps?.let { put("reps", it) }
                            dur?.let { put("durationSec", it) }
                        }
                        vm.addExercise(exMap) { ok, err ->
                            scope.launch { snackbarHostState.showSnackbar(if (ok) "Exercise added" else (err ?: "Add failed")) }
                        }
                        showAddDialog.value = false
                        exName.value = ""; setsIn.value = ""; repsIn.value = ""; durationIn.value = ""
                    }) { Text("Add") }
                },
                dismissButton = { Button(onClick = { showAddDialog.value = false }) { Text("Cancel") } },
                title = { Text("Add Exercise") },
                text = {
                    Column {
                        OutlinedTextField(value = exName.value, onValueChange = { exName.value = it }, label = { Text("Name") })
                        Spacer(Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(value = setsIn.value, onValueChange = { setsIn.value = it.filter { ch -> ch.isDigit() } }, label = { Text("Sets") }, modifier = Modifier.weight(1f))
                            Spacer(Modifier.width(8.dp))
                            OutlinedTextField(value = repsIn.value, onValueChange = { repsIn.value = it.filter { ch -> ch.isDigit() } }, label = { Text("Reps") }, modifier = Modifier.weight(1f))
                            Spacer(Modifier.width(8.dp))
                            OutlinedTextField(value = durationIn.value, onValueChange = { durationIn.value = it.filter { ch -> ch.isDigit() } }, label = { Text("Time (s)") }, modifier = Modifier.weight(1f))
                        }
                    }
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SessionPreview() {
    HealthAndFitnessTheme { SessionScreen(onComplete = {}) }
}
