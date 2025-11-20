package com.example.healthandfitness.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthandfitness.ui.model.GoalsSettings
import com.example.healthandfitness.ui.model.NotificationSettings
import com.example.healthandfitness.ui.model.ProfileSettings
import com.example.healthandfitness.ui.repository.SettingsRepository
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val repo: SettingsRepository = SettingsRepository()
) : ViewModel() {
    fun loadProfile(onResult: (ProfileSettings?) -> Unit) {
        viewModelScope.launch {
            try {
                onResult(repo.getProfile())
            } catch (e: Exception) {
                onResult(null)
            }
        }
    }

    fun loadGoals(onResult: (GoalsSettings?) -> Unit) {
        viewModelScope.launch {
            try {
                onResult(repo.getGoals())
            } catch (e: Exception) {
                onResult(null)
            }
        }
    }

    fun loadNotifications(onResult: (NotificationSettings?) -> Unit) {
        viewModelScope.launch {
            try {
                onResult(repo.getNotifications())
            } catch (e: Exception) {
                onResult(null)
            }
        }
    }

    fun saveProfile(data: ProfileSettings, onResult: (Boolean, String?) -> Unit = {_,_->}) {
        viewModelScope.launch {
            try {
                repo.saveProfile(data)
                onResult(true, null)
            } catch (e: Exception) {
                onResult(false, e.message)
            }
        }
    }

    fun saveGoals(data: GoalsSettings, onResult: (Boolean, String?) -> Unit = {_,_->}) {
        viewModelScope.launch {
            try {
                repo.saveGoals(data)
                onResult(true, null)
            } catch (e: Exception) {
                onResult(false, e.message)
            }
        }
    }

    fun saveNotifications(data: NotificationSettings, onResult: (Boolean, String?) -> Unit = {_,_->}) {
        viewModelScope.launch {
            try {
                repo.saveNotifications(data)
                onResult(true, null)
            } catch (e: Exception) {
                onResult(false, e.message)
            }
        }
    }
}
