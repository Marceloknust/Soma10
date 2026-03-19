package com.soma10.domain.repository

import com.soma10.data.local.entities.ScoreEntity
import kotlinx.coroutines.flow.Flow

/**
 * Interface do repositório de pontuações
 */
interface IScoreRepository {
    
    /**
     * Salva uma pontuação
     */
    suspend fun saveScore(score: Int, coins: Int)
    
    /**
     * Obtém a pontuação mais alta
     */
    fun getHighScore(): Flow<Int>
    
    /**
     * Obtém as top 10 pontuações
     */
    fun getTopScores(): Flow<List<ScoreEntity>>
    
    /**
     * Obtém o total de moedas
     */
    fun getTotalCoins(): Flow<Int>
    
    /**
     * Reseta todas as pontuações
     */
    suspend fun resetScores()
    
    /**
     * Salva a data em que o desafio diário foi completado
     */
    suspend fun saveDailyChallengeCompletedDate(dateString: String)
    
    /**
     * Obtém a data em que o desafio diário foi completado
     */
    fun getDailyChallengeCompletedDate(): Flow<String?>
    
    /**
     * Salva o estado do jogo em andamento para um modo específico
     */
    suspend fun saveGameInProgress(mode: String, gameStateJson: String)
    
    /**
     * Obtém o estado do jogo em andamento para um modo específico
     */
    fun getGameInProgress(mode: String): Flow<String?>
    
    /**
     * Verifica se há um jogo em andamento para um modo específico
     */
    fun hasGameInProgress(mode: String): Flow<Boolean>
    
    /**
     * Limpa o jogo em andamento para um modo específico
     */
    suspend fun clearGameInProgress(mode: String)
    
    /**
     * Reseta TUDO (pontuações, moedas, jogos salvos)
     */
    suspend fun resetAllData()
}
