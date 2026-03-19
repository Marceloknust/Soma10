package com.soma10.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.soma10.data.repository.SettingsRepository
import kotlinx.coroutines.flow.StateFlow

import androidx.lifecycle.viewModelScope // Add import
import kotlinx.coroutines.launch // Add import
import com.soma10.domain.repository.IScoreRepository

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val scoreRepository: IScoreRepository
) : ViewModel() {
    
    val isDarkTheme: StateFlow<Boolean> = settingsRepository.isDarkTheme
    val isSoundEnabled: StateFlow<Boolean> = settingsRepository.isSoundEnabled
    val isVibrationEnabled: StateFlow<Boolean> = settingsRepository.isVibrationEnabled
    
    fun setDarkTheme(enabled: Boolean) {
        settingsRepository.setDarkTheme(enabled)
    }
    
    fun setSoundEnabled(enabled: Boolean) {
        settingsRepository.setSoundEnabled(enabled)
    }
    
    fun setVibrationEnabled(enabled: Boolean) {
        settingsRepository.setVibrationEnabled(enabled)
    }
    
    fun resetProgress() {
        viewModelScope.launch {
            scoreRepository.resetAllData()
        }
    }
}

class SettingsViewModelFactory(
    private val settingsRepository: SettingsRepository,
    private val scoreRepository: IScoreRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SettingsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SettingsViewModel(settingsRepository, scoreRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
