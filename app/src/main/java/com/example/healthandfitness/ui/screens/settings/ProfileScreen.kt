package com.example.healthandfitness.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.healthandfitness.R
import com.example.healthandfitness.ui.components.SectionHeader
import com.example.healthandfitness.ui.model.ProfileSettings
import com.example.healthandfitness.ui.theme.HealthAndFitnessTheme
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.healthandfitness.ui.viewmodel.SettingsViewModel
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import android.util.Patterns

@Composable
fun ProfileScreen(onSave: (ProfileSettings) -> Unit = {}, modifier: Modifier = Modifier) {
    val settingsViewModel: SettingsViewModel = viewModel()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val name = remember { mutableStateOf("") }
    val email = remember { mutableStateOf("") }
    val age = remember { mutableStateOf("") }
    val gender = remember { mutableStateOf("") }
    val heightCm = remember { mutableStateOf("") }
    val weightKg = remember { mutableStateOf("") }
    val emailError = remember { mutableStateOf<String?>(null) }
    val heightError = remember { mutableStateOf<String?>(null) }
    val weightError = remember { mutableStateOf<String?>(null) }

    // Fitness level dropdown
    val fitnessLevels = listOf("Beginner", "Intermediate", "Advanced")
    val fitnessLevel = remember { mutableStateOf(fitnessLevels.first()) }
    val fitnessExpanded = remember { mutableStateOf(false) }

    // Units & preferences
    val useImperial = remember { mutableStateOf(false) }
    val distanceUnit = remember { mutableStateOf("km") }
    val caloriesUnit = remember { mutableStateOf("kcal") }

    // Connections
    val connectGoogleFit = remember { mutableStateOf(false) }
    val connectWearable = remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        settingsViewModel.loadProfile { data ->
            if (data != null) {
                name.value = data.name
                email.value = data.email
                age.value = data.age?.toString() ?: ""
                gender.value = data.gender
                heightCm.value = data.heightCm?.toString() ?: ""
                weightKg.value = data.weightKg?.toString() ?: ""
                fitnessLevel.value = data.fitnessLevel
                useImperial.value = data.useImperial
                distanceUnit.value = data.distanceUnit
                caloriesUnit.value = data.caloriesUnit
                connectGoogleFit.value = data.connectGoogleFit
                connectWearable.value = data.connectWearable
            } else {
                scope.launch { snackbarHostState.showSnackbar("Couldn't load profile") }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        SnackbarHost(hostState = snackbarHostState)
        SectionHeader(
            title = "Profile",
            subtitle = "Update your basic info",
            imageRes = R.drawable.ic_settings
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = name.value, onValueChange = { name.value = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth(0.92f))
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = email.value,
            onValueChange = { email.value = it },
            label = { Text("Email") },
            isError = emailError.value != null,
            supportingText = { emailError.value?.let { Text(it) } },
            modifier = Modifier.fillMaxWidth(0.92f)
        )
        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(0.92f)) {
            OutlinedTextField(
                value = age.value,
                onValueChange = { age.value = it.filter { c -> c.isDigit() } },
                label = { Text("Age") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(12.dp))
            OutlinedTextField(
                value = gender.value,
                onValueChange = { gender.value = it },
                label = { Text("Gender") },
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(0.92f)) {
            OutlinedTextField(
                value = heightCm.value,
                onValueChange = { heightCm.value = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("Height (cm)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = heightError.value != null,
                supportingText = { heightError.value?.let { Text(it) } },
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(12.dp))
            OutlinedTextField(
                value = weightKg.value,
                onValueChange = { weightKg.value = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("Weight (kg)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = weightError.value != null,
                supportingText = { weightError.value?.let { Text(it) } },
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(8.dp))
        // Fitness level dropdown
        Box(modifier = Modifier.fillMaxWidth(0.92f)) {
            OutlinedTextField(
                value = fitnessLevel.value,
                onValueChange = { },
                label = { Text("Fitness Level") },
                readOnly = true,
                trailingIcon = {
                    IconButton(onClick = { fitnessExpanded.value = !fitnessExpanded.value }) {
                        Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
            DropdownMenu(expanded = fitnessExpanded.value, onDismissRequest = { fitnessExpanded.value = false }) {
                fitnessLevels.forEach { level ->
                    DropdownMenuItem(text = { Text(level) }, onClick = {
                        fitnessLevel.value = level
                        fitnessExpanded.value = false
                    })
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        // Units & preferences
        Row(modifier = Modifier.fillMaxWidth(0.92f), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = useImperial.value, onCheckedChange = { useImperial.value = it })
            Text("Use Imperial (lbs/ft)", modifier = Modifier.padding(start = 8.dp))
        }
        Row(modifier = Modifier.fillMaxWidth(0.92f)) {
            OutlinedTextField(value = distanceUnit.value, onValueChange = { distanceUnit.value = it }, label = { Text("Distance Unit") }, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(12.dp))
            OutlinedTextField(value = caloriesUnit.value, onValueChange = { caloriesUnit.value = it }, label = { Text("Calories Unit") }, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        // Connected devices
        Row(modifier = Modifier.fillMaxWidth(0.92f), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = connectGoogleFit.value, onCheckedChange = { connectGoogleFit.value = it })
            Text("Connect Google Fit", modifier = Modifier.padding(start = 8.dp))
        }
        Row(modifier = Modifier.fillMaxWidth(0.92f), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = connectWearable.value, onCheckedChange = { connectWearable.value = it })
            Text("Connect Wearable", modifier = Modifier.padding(start = 8.dp))
        }
        Spacer(Modifier.height(16.dp))
        // Save button
        Row(modifier = Modifier.fillMaxWidth(0.92f), horizontalArrangement = Arrangement.SpaceBetween) {
            Button(onClick = {
                // Validate required fields
                emailError.value = if (Patterns.EMAIL_ADDRESS.matcher(email.value.trim()).matches()) null else "Enter a valid email"
                val h = heightCm.value.toFloatOrNull()
                val w = weightKg.value.toFloatOrNull()
                heightError.value = if (h != null && h in 80f..250f) null else "Height required (80-250 cm)"
                weightError.value = if (w != null && w in 20f..300f) null else "Weight required (20-300 kg)"
                if (emailError.value != null || heightError.value != null || weightError.value != null) {
                    scope.launch { snackbarHostState.showSnackbar("Fix the highlighted fields") }
                    return@Button
                }
                val profile = ProfileSettings(
                    name = name.value,
                    email = email.value,
                    age = age.value.toIntOrNull(),
                    gender = gender.value,
                    heightCm = heightCm.value.toFloatOrNull(),
                    weightKg = weightKg.value.toFloatOrNull(),
                    fitnessLevel = fitnessLevel.value,
                    useImperial = useImperial.value,
                    distanceUnit = distanceUnit.value,
                    caloriesUnit = caloriesUnit.value,
                    connectGoogleFit = connectGoogleFit.value,
                    connectWearable = connectWearable.value
                )
                // Call provided callback and also persist via ViewModel
                onSave(profile)
                settingsViewModel.saveProfile(profile) { ok, err ->
                    scope.launch {
                        snackbarHostState.showSnackbar(if (ok) "Profile saved" else (err ?: "Save failed"))
                    }
                }
            }) {
                Text("Save")
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfilePreview() {
    HealthAndFitnessTheme { ProfileScreen() }
}
