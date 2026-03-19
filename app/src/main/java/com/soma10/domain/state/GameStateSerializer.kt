package com.soma10.domain.state

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.soma10.domain.model.GameState

/**
 * Utilitário para serializar e deserializar o GameState
 */
object GameStateSerializer {
    
    private val gson: Gson = GsonBuilder()
        .enableComplexMapKeySerialization()
        .create()
    
    /**
     * Serializa o GameState para JSON String
     */
    fun toJson(gameState: GameState): String {
        return gson.toJson(gameState)
    }
    
    /**
     * Deserializa JSON String para GameState
     * Retorna null se houver erro ou string inválida
     */
    fun fromJson(json: String?): GameState? {
        if (json.isNullOrBlank()) return null
        
        return try {
            gson.fromJson(json, GameState::class.java)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
