package com.soma10.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entidade para armazenar pontuações no banco de dados
 */
@Entity(tableName = "scores")
data class ScoreEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val score: Int,
    val coins: Int,
    val timestamp: Long = System.currentTimeMillis()
)
