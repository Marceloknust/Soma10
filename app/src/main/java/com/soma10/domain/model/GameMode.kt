package com.soma10.domain.model

/**
 * Modos de jogo disponíveis
 */
enum class GameMode(
    val displayName: String,
    val maxLinesAdd: Int, // -1 = infinito
    val coinsReward: Int,
    val description: String
) {
    INFINITE(
        displayName = "Modo Infinito",
        maxLinesAdd = -1,
        coinsReward = 5,
        description = "Sem limite de linhas. Jogue no seu ritmo."
    ),
    CHALLENGE(
        displayName = "Modo Desafio",
        maxLinesAdd = 5, // Começa com 5, pode progredir para 4, 3, 2, 1
        coinsReward = 15,
        description = "Limite de 5 linhas. Mais arriscado, mais recompensa!"
    ),
    DAILY(
        displayName = "Desafio Diário",
        maxLinesAdd = -1,
        coinsReward = 10,
        description = "Tabuleiro único do dia com casas bloqueadas."
    );
    
    // Para retrocompatibilidade
    companion object {
        val CLASSIC = INFINITE
    }
}
