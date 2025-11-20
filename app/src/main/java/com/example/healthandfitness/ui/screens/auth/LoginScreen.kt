package com.example.healthandfitness.ui.screens.auth

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.Alignment
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.TextButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.healthandfitness.ui.theme.HealthAndFitnessTheme
import com.example.healthandfitness.ui.components.SectionHeader
import com.example.healthandfitness.R
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.healthandfitness.ui.viewmodel.AuthViewModel
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import com.example.healthandfitness.ui.auth.GoogleSignInHelper
import android.util.Patterns
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    onLogin: () -> Unit,
    onSignup: () -> Unit,
    modifier: Modifier = Modifier
) {
    val authViewModel: AuthViewModel = viewModel()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val googleLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
        val idToken = GoogleSignInHelper.getIdTokenFromResult(res.data)
        if (idToken != null) {
            authViewModel.signInWithGoogle(idToken) { ok, err ->
                scope.launch {
                    if (ok) {
                        snackbarHostState.showSnackbar("Logged in with Google")
                        onLogin()
                    } else {
                        snackbarHostState.showSnackbar(err ?: "Google sign-in failed")
                    }
                }
            }
        }
    }
    val email = remember { mutableStateOf("") }
    val password = remember { mutableStateOf("") }
    val emailError = remember { mutableStateOf<String?>(null) }
    val passwordError = remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Snackbar host with custom colors
        SnackbarHost(hostState = snackbarHostState) { data ->
            androidx.compose.material3.Snackbar(
                snackbarData = data,
                containerColor = if ((data.visuals.message.contains("failed", true) || data.visuals.message.contains("invalid", true))) Color(0xFFB00020) else Color(0xFF2E7D32),
                contentColor = Color.White
            )
        }
        SectionHeader(
            title = "Welcome back",
            subtitle = "Login to continue",
            imageRes = R.drawable.ic_settings
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = email.value,
            onValueChange = { email.value = it },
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
            supportingText = { Text(passwordError.value ?: "Password must be 8+ characters") },
            modifier = Modifier.fillMaxWidth(0.9f)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(0.9f)) {
            val rememberMe = remember { mutableStateOf(true) }
            Checkbox(checked = rememberMe.value, onCheckedChange = { rememberMe.value = it })
            Text(text = "Remember me", modifier = Modifier.padding(top = 12.dp, start = 4.dp))
            Spacer(modifier = Modifier.weight(1f))
            TextButton(onClick = { /* TODO: Forgot password action */ }) { Text("Forgot password?") }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(0.9f).padding(top = 8.dp)) {
            Button(onClick = {
                // Validate
                emailError.value = if (Patterns.EMAIL_ADDRESS.matcher(email.value.trim()).matches()) null else "Enter a valid email"
                passwordError.value = if (password.value.length >= 8) null else "Password must be 8+ characters"
                if (emailError.value == null && passwordError.value == null) {
                    authViewModel.signIn(email.value.trim(), password.value) { ok, err ->
                        scope.launch {
                            if (ok) {
                                snackbarHostState.showSnackbar("Logged in successfully")
                                onLogin()
                            } else {
                                passwordError.value = err ?: "Login failed"
                                snackbarHostState.showSnackbar(passwordError.value!!)
                            }
                        }
                    }
                }
            }) { Text("Login") }
            Spacer(modifier = Modifier.weight(1f))
            Button(onClick = onSignup) { Text("Create account") }
        }
        Spacer(modifier = Modifier.height(8.dp))
        androidx.compose.material3.Button(
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            onClick = {
            // Sign out first to allow account chooser/switch
            GoogleSignInHelper.signOut(context)
            val intent = GoogleSignInHelper.getSignInIntent(context)
            googleLauncher.launch(intent)
        }) { Text("Continue with Google", color = MaterialTheme.colorScheme.onPrimary) }
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginPreview() {
    HealthAndFitnessTheme { LoginScreen(onLogin = {}, onSignup = {}) }
}
