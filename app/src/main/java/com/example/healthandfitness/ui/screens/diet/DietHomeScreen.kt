package com.example.healthandfitness.ui.screens.diet

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.painterResource
import androidx.compose.material3.Icon
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.layout.ContentScale
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.healthandfitness.ui.theme.HealthAndFitnessTheme
import com.example.healthandfitness.ui.components.SectionHeader
import com.example.healthandfitness.R
import com.example.healthandfitness.ui.viewmodel.DietViewModel
import com.example.healthandfitness.ui.model.FoodCatalog
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch

@Composable
fun DietHomeScreen(onSelectMeal: () -> Unit, modifier: Modifier = Modifier) {
    val vm: DietViewModel = viewModel()
    val targets by vm.targets.collectAsState(initial = null)
    val logs by vm.logs.collectAsState(initial = null)
    val showAddDialog = remember { mutableStateOf(false) }
    val showCatalog = remember { mutableStateOf(false) }
    val mealName = remember { mutableStateOf("Breakfast") }
    val caloriesIn = remember { mutableStateOf("") }
    val proteinIn = remember { mutableStateOf("") }
    val carbsIn = remember { mutableStateOf("") }
    val fatIn = remember { mutableStateOf("") }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) { vm.loadToday() }

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp)
    ) {
        SnackbarHost(hostState = snackbarHostState)
        SectionHeader(
            title = "Today's Meals",
            subtitle = "Recommended diet for you",
            imageRes = R.drawable.ic_diet
        )
        val totalCalories = (logs?.get("totals") as? Map<*, *>)?.get("calories")?.let { (it as Number).toInt() } ?: 0
        val goal = (targets?.get("calorieTarget") as? Number)?.toInt() ?: 2000
        val progress = (totalCalories / goal.toFloat()).coerceIn(0f, 1f)
        Text(text = "Calories: $totalCalories / $goal kcal", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp))
        Spacer(modifier = Modifier.height(8.dp))

        // Macro rings (C/P/F)
        run {
            val targ = (targets?.get("calorieTarget") as? Number)?.toInt() ?: 2000
            val cPct = ((targets?.get("carbsPercent") as? Number)?.toInt() ?: 40).coerceIn(0, 100)
            val pPct = ((targets?.get("proteinPercent") as? Number)?.toInt() ?: 30).coerceIn(0, 100)
            val fPct = ((targets?.get("fatPercent") as? Number)?.toInt() ?: 30).coerceIn(0, 100)
            val cTG = (targ * cPct / 100f / 4f)
            val pTG = (targ * pPct / 100f / 4f)
            val fTG = (targ * fPct / 100f / 9f)
            val totals = (logs?.get("totals") as? Map<*, *>)
            val cCG = (totals?.get("carbs") as? Number)?.toInt() ?: 0
            val pCG = (totals?.get("protein") as? Number)?.toInt() ?: 0
            val fCG = (totals?.get("fat") as? Number)?.toInt() ?: 0

            @Composable fun MacroRing(label: String, consumed: Int, target: Float, color: Color) {
                val prog = if (target <= 0f) 0f else (consumed / target).coerceIn(0f, 1.2f)
                Card(modifier = Modifier.weight(1f).padding(6.dp)) {
                    Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        androidx.compose.material3.CircularProgressIndicator(progress = { prog.coerceIn(0f,1f) }, color = color)
                        Spacer(Modifier.height(6.dp))
                        Text(label, style = MaterialTheme.typography.labelLarge)
                        Text("$consumed / ${target.toInt()} g", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth()) {
                MacroRing("Carbs", cCG, cTG, MaterialTheme.colorScheme.primary)
                MacroRing("Protein", pCG, pTG, MaterialTheme.colorScheme.tertiary)
                MacroRing("Fat", fCG, fTG, MaterialTheme.colorScheme.secondary)
            }
        }

        // Simple meals list from logs (names only) if present
        val mealsMap = (logs?.get("meals") as? Map<*, *>)?.toSortedMap(compareBy { it.toString() }) ?: emptyMap()
        LazyColumn(modifier = Modifier.padding(horizontal = 8.dp)) {
            items(mealsMap.keys.toList()) { key ->
                val itemsList = (mealsMap[key] as? List<Map<String, Any?>>).orEmpty()
                Card(modifier = Modifier.padding(vertical = 6.dp)) {
                    Column(Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val label = key.toString()
                            val iconRes = when {
                                label.contains("breakfast", true) -> R.drawable.ic_meal_breakfast
                                label.contains("lunch", true) -> R.drawable.ic_meal_lunch
                                label.contains("dinner", true) -> R.drawable.ic_meal_dinner
                                else -> R.drawable.ic_meal_lunch
                            }
                            Icon(painter = painterResource(id = iconRes), contentDescription = null, modifier = Modifier.size(24.dp))
                            Text(text = label, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(start = 12.dp))
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        itemsList.forEach { itMap ->
                            val kcal = (itMap["calories"] as? Number)?.toInt() ?: 0
                            val pr = (itMap["protein"] as? Number)?.toInt() ?: 0
                            val cb = (itMap["carbs"] as? Number)?.toInt() ?: 0
                            val ft = (itMap["fat"] as? Number)?.toInt() ?: 0
                            Text(text = "• ${kcal} kcal  (P${pr} / C${cb} / F${ft})", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth()) {
            Button(onClick = { showAddDialog.value = true }, modifier = Modifier.padding(16.dp)) { Text("Add Meal") }
            Spacer(Modifier.weight(1f))
            Button(onClick = { showCatalog.value = true }, modifier = Modifier.padding(16.dp)) { Text("Add from Catalog") }
            Button(onClick = {
                vm.addWaterLiters(0.25f) { ok, err ->
                    val msg = if (ok) "Added 250ml water" else (err ?: "Failed to add water")
                    scope.launch { snackbarHostState.showSnackbar(msg) }
                }
            }, modifier = Modifier.padding(16.dp)) { Text("+250ml") }
        }

        if (showAddDialog.value) {
            AlertDialog(
                onDismissRequest = { showAddDialog.value = false },
                confirmButton = {
                    Button(onClick = {
                        val cals = caloriesIn.value.toIntOrNull() ?: 0
                        val pr = proteinIn.value.toIntOrNull() ?: 0
                        val cb = carbsIn.value.toIntOrNull() ?: 0
                        val ft = fatIn.value.toIntOrNull() ?: 0
                        vm.addMeal(mealName.value, cals, cb, pr, ft) { ok, err ->
                            val msg = if (ok) "Meal added" else (err ?: "Failed to add meal")
                            scope.launch { snackbarHostState.showSnackbar(msg) }
                        }
                        showAddDialog.value = false
                    }) { Text("Add") }
                },
                dismissButton = { Button(onClick = { showAddDialog.value = false }) { Text("Cancel") } },
                title = { Text("Add Meal Item") },
                text = {
                    Column {
                        OutlinedTextField(value = mealName.value, onValueChange = { mealName.value = it }, label = { Text("Meal (Breakfast/Lunch/Dinner)") })
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(value = caloriesIn.value, onValueChange = { caloriesIn.value = it.filter { ch -> ch.isDigit() } }, label = { Text("Calories") })
                        Spacer(Modifier.height(8.dp))
                        Row(Modifier.fillMaxWidth()) {
                            OutlinedTextField(value = proteinIn.value, onValueChange = { proteinIn.value = it.filter { ch -> ch.isDigit() } }, label = { Text("Protein (g)") }, modifier = Modifier.weight(1f))
                            Spacer(Modifier.width(8.dp))
                            OutlinedTextField(value = carbsIn.value, onValueChange = { carbsIn.value = it.filter { ch -> ch.isDigit() } }, label = { Text("Carbs (g)") }, modifier = Modifier.weight(1f))
                            Spacer(Modifier.width(8.dp))
                            OutlinedTextField(value = fatIn.value, onValueChange = { fatIn.value = it.filter { ch -> ch.isDigit() } }, label = { Text("Fat (g)") }, modifier = Modifier.weight(1f))
                        }
                    }
                }
            )
        }

        if (showCatalog.value) {
            val query = remember { mutableStateOf("") }
            val qty = remember { mutableStateOf(100) }
            AlertDialog(
                onDismissRequest = { showCatalog.value = false },
                confirmButton = {
                    Button(onClick = { showCatalog.value = false }) { Text("Close") }
                },
                title = { Text("Food Catalog") },
                text = {
                    Column {
                        OutlinedTextField(value = query.value, onValueChange = { query.value = it }, label = { Text("Search food") })
                        Spacer(Modifier.height(8.dp))
                        val results = FoodCatalog.items.filter { it.name.contains(query.value, true) }
                        results.forEach { f ->
                            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                                Column(Modifier.padding(12.dp)) {
                                    Text(f.name, style = MaterialTheme.typography.titleMedium)
                                    Text("Per ${f.perGrams}g: ${f.calories} kcal, P${f.protein} C${f.carbs} F${f.fat}")
                                    Spacer(Modifier.height(6.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        OutlinedTextField(value = qty.value.toString(), onValueChange = { v -> qty.value = v.filter { it.isDigit() }.toIntOrNull() ?: 100 }, label = { Text("Qty (g)") }, modifier = Modifier.weight(1f))
                                        Spacer(Modifier.width(8.dp))
                                        Button(onClick = {
                                            val ratio = qty.value / f.perGrams.toFloat()
                                            val cals = (f.calories * ratio).toInt()
                                            val pr = (f.protein * ratio).toInt()
                                            val cb = (f.carbs * ratio).toInt()
                                            val ft = (f.fat * ratio).toInt()
                                            vm.addMeal(mealName.value, cals, cb, pr, ft) { ok, err ->
                                                val msg = if (ok) "${f.name} added" else (err ?: "Failed")
                                                scope.launch { snackbarHostState.showSnackbar(msg) }
                                            }
                                        }) { Text("Add") }
                                    }
                                }
                            }
                        }
                    }
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DietHomePreview() {
    HealthAndFitnessTheme { DietHomeScreen(onSelectMeal = {}) }
}
