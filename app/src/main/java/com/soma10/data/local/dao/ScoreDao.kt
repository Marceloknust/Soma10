package com.soma10.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.soma10.data.local.entities.ScoreEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO para operações de pontuação
 */
@Dao
interface ScoreDao {
    
    /**
     * Insere uma nova pontuação
     */
    @Insert
    suspend fun insertScore(score: ScoreEntity)
    
    /**
     * Obtém a pontuação mais alta
     */
    @Query("SELECT MAX(score) FROM scores")
    fun getHighScore(): Flow<Int?>
    
    /**
     * Obtém todas as pontuações ordenadas por valor
     */
    @Query("SELECT * FROM scores ORDER BY score DESC LIMIT 10")
    fun getTopScores(): Flow<List<ScoreEntity>>
    
    /**
     * Obtém o total de moedas acumuladas
     */
    @Query("SELECT SUM(coins) FROM scores")
    fun getTotalCoins(): Flow<Int?>
    
    /**
     * Deleta todas as pontuações (para reset)
     */
    @Query("DELETE FROM scores")
    suspend fun deleteAllScores()
}
