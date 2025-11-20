package com.example.healthandfitness.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthandfitness.ui.repository.AuthRepository
import com.example.healthandfitness.ui.repository.SettingsRepository
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.launch

class AuthViewModel(
    private val repo: AuthRepository = AuthRepository(),
    private val settingsRepo: SettingsRepository = SettingsRepository()
) : ViewModel() {

    fun currentUser(): FirebaseUser? = repo.currentUser()

    fun signIn(email: String, password: String, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            try {
                val res = repo.signIn(email, password)
                res.user?.let { settingsRepo.ensureProfileFromFirebaseUser(it) }
                onResult(true, null)
            } catch (e: Exception) {
                onResult(false, e.message)
            }
        }
    }

    fun signUp(email: String, password: String, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            try {
                val res = repo.signUp(email, password)
                res.user?.let { settingsRepo.ensureProfileFromFirebaseUser(it) }
                onResult(true, null)
            } catch (e: Exception) {
                onResult(false, e.message)
            }
        }
    }

    fun signOut() = repo.signOut()

    fun signInWithGoogle(idToken: String, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            try {
                val res = repo.signInWithGoogle(idToken)
                res.user?.let { settingsRepo.ensureProfileFromFirebaseUser(it) }
                onResult(true, null)
            } catch (e: Exception) {
                onResult(false, e.message)
            }
        }
    }
}
