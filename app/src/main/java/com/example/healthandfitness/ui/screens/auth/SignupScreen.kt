package com.example.healthandfitness.ui.screens.auth

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.Checkbox
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.healthandfitness.ui.theme.HealthAndFitnessTheme
import com.example.healthandfitness.ui.components.SectionHeader
import com.example.healthandfitness.R
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Icon
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.healthandfitness.ui.viewmodel.AuthViewModel
import android.util.Patterns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.TextButton
import androidx.compose.ui.platform.LocalContext
import com.example.healthandfitness.ui.auth.GoogleSignInHelper
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.launch

@Composable
fun SignupScreen(
    onSignup: () -> Unit,
    onLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val authViewModel: AuthViewModel = viewModel()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val googleLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
        val idToken = GoogleSignInHelper.getIdTokenFromResult(res.data)
        if (idToken != null) authViewModel.signInWithGoogle(idToken) { ok, err ->
            scope.launch {
                if (ok) {
                    snackbarHostState.showSnackbar("Signed in with Google")
                    onSignup()
                } else {
                    snackbarHostState.showSnackbar(err ?: "Google sign-in failed")
                }
            }
        }
    }
    val name = remember { mutableStateOf("") }
    val email = remember { mutableStateOf("") }
    val password = remember { mutableStateOf("") }
    val confirmPassword = remember { mutableStateOf("") }
    val age = remember { mutableStateOf("") }
    val heightCm = remember { mutableStateOf("") }
    val weightKg = remember { mutableStateOf("") }
    val gender = remember { mutableStateOf("") }
    val activityLevel = remember { mutableStateOf("") }
    val activityExpanded = remember { mutableStateOf(false) }
    val agree = remember { mutableStateOf(true) }

    // Validation states
    val emailError = remember { mutableStateOf<String?>(null) }
    val passwordError = remember { mutableStateOf<String?>(null) }
    val confirmError = remember { mutableStateOf<String?>(null) }
    val ageError = remember { mutableStateOf<String?>(null) }
    val heightError = remember { mutableStateOf<String?>(null) }
    val weightError = remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SnackbarHost(hostState = snackbarHostState) { data ->
            androidx.compose.material3.Snackbar(
                snackbarData = data,
                containerColor = if ((data.visuals.message.contains("failed", true) || data.visuals.message.contains("invalid", true))) Color(0xFFB00020) else Color(0xFF2E7D32),
                contentColor = Color.White
            )
        }
        SectionHeader(
            title = "Create your account",
            subtitle = "Start your fitness journey",
            imageRes = R.drawable.ic_workout
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = name.value,
            onValueChange = { name.value = it },
            label = { Text("Name") },
            leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(0.9f)
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = email.value,
            onValueChange = { email.value = it },
            label = { Text("Email") },
            leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            isError = emailError.value != null,
            supportingText = { emailError.value?.let { Text(it) } },
            modifier = Modifier.fillMaxWidth(0.9f)
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = password.value,
            onValueChange = { password.value = it },
            label = { Text("Password") },
            leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            visualTransformation = PasswordVisualTransformation(),
            isError = passwordError.value != null,
            supportingText = { Text(passwordError.value ?: "8+ characters, use a mix of letters & numbers") },
            modifier = Modifier.fillMaxWidth(0.9f)
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = confirmPassword.value,
            onValueChange = { confirmPassword.value = it },
            label = { Text("Confirm Password") },
            leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            visualTransformation = PasswordVisualTransformation(),
            isError = confirmError.value != null,
            supportingText = { Text(confirmError.value ?: "Repeat the same password") },
            modifier = Modifier.fillMaxWidth(0.9f)
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = age.value,
            onValueChange = { age.value = it },
            label = { Text("Age") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            isError = ageError.value != null,
            supportingText = { ageError.value?.let { Text(it) } },
            modifier = Modifier.fillMaxWidth(0.9f)
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = heightCm.value,
            onValueChange = { heightCm.value = it },
            label = { Text("Height (cm)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            isError = heightError.value != null,
            supportingText = { heightError.value?.let { Text(it) } },
            modifier = Modifier.fillMaxWidth(0.9f)
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = weightKg.value,
            onValueChange = { weightKg.value = it },
            label = { Text("Weight (kg)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            isError = weightError.value != null,
            supportingText = { weightError.value?.let { Text(it) } },
            modifier = Modifier.fillMaxWidth(0.9f)
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(value = gender.value, onValueChange = { gender.value = it }, label = { Text("Gender") }, modifier = Modifier.fillMaxWidth(0.9f))
        Spacer(modifier = Modifier.height(8.dp))
            // Activity Level dropdown (non-exposed, stable)
        androidx.compose.foundation.layout.Box(modifier = Modifier.fillMaxWidth(0.9f)) {
            OutlinedTextField(
                value = activityLevel.value,
                onValueChange = { activityLevel.value = it },
                label = { Text("Activity Level") },
                readOnly = true,
                trailingIcon = { androidx.compose.material3.IconButton(onClick = { activityExpanded.value = !activityExpanded.value }) {
                    androidx.compose.material3.Icon(
                        imageVector = Icons.Filled.ArrowDropDown,
                        contentDescription = null
                    )
                } },
                modifier = Modifier.fillMaxWidth()
            )
            androidx.compose.material3.DropdownMenu(expanded = activityExpanded.value, onDismissRequest = { activityExpanded.value = false }) {
                listOf("Sedentary", "Lightly Active", "Active", "Very Active").forEach { level ->
                    androidx.compose.material3.DropdownMenuItem(text = { Text(level) }, onClick = {
                        activityLevel.value = level
                        activityExpanded.value = false
                    })
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(0.9f)) {
            Checkbox(checked = agree.value, onCheckedChange = { agree.value = it })
            Text(text = "I agree to the Terms & Privacy Policy", modifier = Modifier.padding(top = 12.dp))
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth(0.9f)) {
            Button(onClick = {
                // Validate
                emailError.value = if (Patterns.EMAIL_ADDRESS.matcher(email.value.trim()).matches()) null else "Enter a valid email"
                passwordError.value = if (password.value.length >= 8) null else "Password must be 8+ characters"
                confirmError.value = if (confirmPassword.value == password.value) null else "Passwords don't match"
                ageError.value = age.value.toIntOrNull()?.let { if (it in 10..100) null else "Age must be 10-100" } ?: "Enter a valid age"
                heightError.value = heightCm.value.toFloatOrNull()?.let { if (it in 80f..250f) null else "Height must be 80-250 cm" } ?: "Enter a valid height"
                weightError.value = weightKg.value.toFloatOrNull()?.let { if (it in 20f..300f) null else "Weight must be 20-300 kg" } ?: "Enter a valid weight"
                if (listOf(emailError, passwordError, confirmError, ageError, heightError, weightError).all { it.value == null } && agree.value) {
                    authViewModel.signUp(email.value.trim(), password.value) { ok, err ->
                        scope.launch {
                            if (ok) {
                                snackbarHostState.showSnackbar("Account created")
                                onSignup()
                            } else {
                                passwordError.value = err ?: "Sign up failed"
                                snackbarHostState.showSnackbar(passwordError.value!!)
                            }
                        }
                    }
                }
            }) { Text("Sign Up") }
            Spacer(modifier = Modifier.weight(1f))
            Button(onClick = onLogin) { Text("Back to Login") }
        }
        Spacer(modifier = Modifier.height(8.dp))
        androidx.compose.material3.Button(
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            onClick = {
                // Force account chooser to allow selecting different Google account
                GoogleSignInHelper.signOut(context)
                val intent = GoogleSignInHelper.getSignInIntent(context)
                googleLauncher.launch(intent)
            }
        ) { Text("Continue with Google", color = MaterialTheme.colorScheme.onPrimary) }
    }
}

@Preview(showBackground = true)
@Composable
private fun SignupPreview() {
    HealthAndFitnessTheme { SignupScreen(onSignup = {}, onLogin = {}) }
}
