package com.soma10.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.soma10.domain.repository.IScoreRepository

/**
 * Factory para criar GameViewModel com dependências
 */
class GameViewModelFactory(
    private val scoreRepository: IScoreRepository
) : ViewModelProvider.Factory {
    
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GameViewModel::class.java)) {
            return GameViewModel(scoreRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
