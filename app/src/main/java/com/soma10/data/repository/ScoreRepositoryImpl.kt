package com.soma10.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.soma10.data.local.dao.ScoreDao
import com.soma10.data.local.entities.ScoreEntity
import com.soma10.domain.repository.IScoreRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/**
 * Implementação do repositório de pontuações
 */
class ScoreRepositoryImpl(
    private val scoreDao: ScoreDao,
    private val context: Context
) : IScoreRepository {
    
    private val prefs: SharedPreferences by lazy {
        context.getSharedPreferences("soma10_prefs", Context.MODE_PRIVATE)
    }
    
    private val _dailyChallengeDate = MutableStateFlow<String?>(null)
    
    // Cache para jogos em andamento
    private val _gamesInProgress = mutableMapOf<String, MutableStateFlow<String?>>()
    
    init {
        // Carrega a data salva
        _dailyChallengeDate.value = prefs.getString(KEY_DAILY_CHALLENGE_DATE, null)
        
        // Carrega jogos em andamento
        listOf("INFINITE", "CHALLENGE", "DAILY").forEach { mode ->
            val key = "${KEY_GAME_IN_PROGRESS}_$mode"
            val flow = MutableStateFlow(prefs.getString(key, null))
            _gamesInProgress[mode] = flow
        }
    }
    
    override suspend fun saveScore(score: Int, coins: Int) {
        val scoreEntity = ScoreEntity(
            score = score,
            coins = coins
        )
        scoreDao.insertScore(scoreEntity)
    }
    
    override fun getHighScore(): Flow<Int> {
        return scoreDao.getHighScore().map { it ?: 0 }
    }
    
    override fun getTopScores(): Flow<List<ScoreEntity>> {
        return scoreDao.getTopScores()
    }
    
    override fun getTotalCoins(): Flow<Int> {
        return scoreDao.getTotalCoins().map { it ?: 0 }
    }
    
    override suspend fun resetScores() {
        scoreDao.deleteAllScores()
    }
    
    override suspend fun saveDailyChallengeCompletedDate(dateString: String) {
        prefs.edit().putString(KEY_DAILY_CHALLENGE_DATE, dateString).apply()
        _dailyChallengeDate.value = dateString
    }
    
    override fun getDailyChallengeCompletedDate(): Flow<String?> {
        return _dailyChallengeDate
    }
    
    override suspend fun saveGameInProgress(mode: String, gameStateJson: String) {
        val key = "${KEY_GAME_IN_PROGRESS}_$mode"
        prefs.edit().putString(key, gameStateJson).apply()
        _gamesInProgress.getOrPut(mode) { MutableStateFlow(null) }.value = gameStateJson
    }
    
    override fun getGameInProgress(mode: String): Flow<String?> {
        return _gamesInProgress.getOrPut(mode) { 
            val key = "${KEY_GAME_IN_PROGRESS}_$mode"
            MutableStateFlow(prefs.getString(key, null))
        }
    }
    
    override fun hasGameInProgress(mode: String): Flow<Boolean> {
        return getGameInProgress(mode).map { it != null }
    }
    
    override suspend fun clearGameInProgress(mode: String) {
        val key = "${KEY_GAME_IN_PROGRESS}_$mode"
        prefs.edit().remove(key).apply()
        _gamesInProgress[mode]?.value = null
    }
    
    override suspend fun resetAllData() {
        // Limpa banco de dados
        scoreDao.deleteAllScores()
        
        // Limpa SharedPreferences (todos os dados)
        prefs.edit().clear().apply()
        
        // Atualiza fluxos em memória
        _dailyChallengeDate.value = null
        _gamesInProgress.forEach { (_, flow) -> flow.value = null }
    }
    
    companion object {
        private const val KEY_DAILY_CHALLENGE_DATE = "daily_challenge_completed_date"
        private const val KEY_GAME_IN_PROGRESS = "game_in_progress"
    }
}
