package com.example.healthandfitness.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import com.example.healthandfitness.ui.viewmodel.HomeViewModel
import com.example.healthandfitness.ui.viewmodel.DietViewModel
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import com.example.healthandfitness.ui.theme.HealthAndFitnessTheme
import com.example.healthandfitness.ui.components.SectionHeader
import com.example.healthandfitness.R

@Composable
fun HomeScreen(onStartWorkout: () -> Unit, onDiet: () -> Unit, onProgress: () -> Unit, modifier: Modifier = Modifier) {
    val vm: HomeViewModel = viewModel()
    val today by vm.today.collectAsState(initial = null)
    LaunchedEffect(Unit) { vm.loadToday() }
    val dietVm: DietViewModel = viewModel()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    Column(
        modifier = modifier
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        Color(0xFFEFF6FF)
                    )
                )
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SnackbarHost(hostState = snackbarHostState)
        SectionHeader(
            title = "Hi, ready for today's workout?",
            subtitle = "Your daily overview",
            imageRes = R.drawable.ic_gym_dumbbell
        )
        Spacer(modifier = Modifier.height(8.dp))
        // Macro rings (C/P/F)
        Row(modifier = Modifier.fillMaxWidth()) {
            val targ = today?.caloriesTarget ?: 2000
            val cPct = (today?.carbsPercent ?: 40).coerceIn(0, 100)
            val pPct = (today?.proteinPercent ?: 30).coerceIn(0, 100)
            val fPct = (today?.fatPercent ?: 30).coerceIn(0, 100)
            val cTG = (targ * cPct / 100f / 4f)
            val pTG = (targ * pPct / 100f / 4f)
            val fTG = (targ * fPct / 100f / 9f)
            val cCG = today?.carbsConsumedG ?: 0
            val pCG = today?.proteinConsumedG ?: 0
            val fCG = today?.fatConsumedG ?: 0

            @Composable fun MacroRing(label: String, consumed: Int, target: Float, color: Color) {
                val prog = if (target <= 0f) 0f else (consumed / target).coerceIn(0f, 1.2f)
                Card(modifier = Modifier.weight(1f).padding(6.dp)) {
                    Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        androidx.compose.material3.CircularProgressIndicator(progress = { prog.coerceIn(0f,1f) }, color = color)
                        Spacer(Modifier.height(6.dp))
                        Text("$label", style = MaterialTheme.typography.labelLarge)
                        Text("$consumed / ${target.toInt()} g", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            MacroRing("Carbs", cCG, cTG, MaterialTheme.colorScheme.primary)
            MacroRing("Protein", pCG, pTG, MaterialTheme.colorScheme.tertiary)
            MacroRing("Fat", fCG, fTG, MaterialTheme.colorScheme.secondary)
        }
        Row(modifier = Modifier.fillMaxWidth()) {
            Card(modifier = Modifier.weight(1f).padding(6.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Text("Calories", style = MaterialTheme.typography.labelLarge)
                    val cals = today?.caloriesConsumed ?: 0
                    val targ = today?.caloriesTarget
                    Text(if (targ != null) "$cals / $targ" else "$cals", style = MaterialTheme.typography.headlineMedium)
                }
            }
            Card(modifier = Modifier.weight(1f).padding(6.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Text("Workout %", style = MaterialTheme.typography.labelLarge)
                    val planned = today?.workoutPlanned == true
                    val done = today?.workoutCompleted == true
                    val pct = if (!planned) 0 else if (done) 100 else 0
                    Text("${pct}%", style = MaterialTheme.typography.headlineMedium)
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth()) {
            Card(modifier = Modifier.weight(1f).padding(6.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Text("Steps", style = MaterialTheme.typography.labelLarge)
                    Text("${today?.steps ?: 0}", style = MaterialTheme.typography.headlineMedium)
                }
            }
            Card(modifier = Modifier.weight(1f).padding(6.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Text("Hydration", style = MaterialTheme.typography.labelLarge)
                    val water = today?.let { it.waterConsumedLiters } ?: 0f
                    val wTarget = today?.waterTargetLiters ?: 2f
                    Text("${String.format("%.1f", water)} / ${String.format("%.1f", wTarget)} L", style = MaterialTheme.typography.headlineSmall)
                    val wProg = (water / (if (wTarget <= 0f) 2f else wTarget)).coerceIn(0f, 1f)
                    androidx.compose.material3.LinearProgressIndicator(progress = { wProg }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp))
                    Spacer(Modifier.height(6.dp))
                    Button(onClick = {
                        dietVm.addWaterLiters(0.25f) { ok, err ->
                            val msg = if (ok) "Added 250ml water" else (err ?: "Failed to add water")
                            scope.launch { snackbarHostState.showSnackbar(msg) }
                        }
                    }) { Text("+250ml") }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = onStartWorkout, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) { Text("Start Workout") }
        Row(modifier = Modifier.fillMaxWidth()) {
            Button(onClick = onDiet, modifier = Modifier.weight(1f).padding(top = 8.dp, end = 4.dp)) { Text("Diet") }
            Button(onClick = onProgress, modifier = Modifier.weight(1f).padding(top = 8.dp, start = 4.dp)) { Text("Progress") }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomePreview() {
    HealthAndFitnessTheme { HomeScreen({}, {}, {}) }
}
