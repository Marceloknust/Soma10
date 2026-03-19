package com.soma10.domain.model

/**
 * Estado completo do jogo
 */
data class GameState(
    val board: GameBoard = GameBoard.createRandom(),
    val score: Int = 0,
    val coins: Int = 0,
    val hints: Int = 3,
    val comboCount: Int = 0,
    val selectedCell: Cell? = null,
    val isGameOver: Boolean = false,
    val message: String? = null,
    val gameMode: GameMode = GameMode.INFINITE,
    val showDailyCompleteDialog: Boolean = false,
    
    // Sistema de Combo Temporal
    val lastMatchTime: Long = 0L, // Timestamp do último match válido
    val comboMultiplier: Int = 1, // Multiplicador atual (1, 2, 4, 8, 16, 32)
    
    // Modo Desafio - Limite de Linhas
    val linesAdded: Int = 0, // Quantas linhas já foram adicionadas
    val challengeLevel: Int = 5, // Nível do desafio (5, 4, 3, 2, 1 linhas permitidas)
    
    // Vitória
    val showVictoryDialog: Boolean = false,
    
    // Inventário de Power-Ups
    val inventory: Map<String, Int> = emptyMap(),
    val activePowerUp: String? = null // Power-up aguardando ação do usuário (seleção)
) {
    companion object {
        const val COMBO_TIMEOUT_MS = 5000L // 5 segundos para manter combo
        const val MAX_COMBO_MULTIPLIER = 32
        const val POINTS_PER_COIN = 5000 // 1 moeda a cada 5000 pontos (34k = ~6 moedas)
        const val CHALLENGE_BONUS_PERCENT = 20 // +20% moedas no modo desafio
    }
    
    /**
     * Verifica se o combo ainda está ativo (dentro dos 5 segundos)
     */
    fun isComboActive(currentTime: Long): Boolean {
        return lastMatchTime > 0 && (currentTime - lastMatchTime) < COMBO_TIMEOUT_MS
    }
    
    /**
     * Tempo restante do combo em milissegundos
     */
    fun getComboTimeRemaining(currentTime: Long): Long {
        if (lastMatchTime == 0L) return 0L
        val remaining = COMBO_TIMEOUT_MS - (currentTime - lastMatchTime)
        return remaining.coerceAtLeast(0L)
    }
    
    /**
     * Progresso do timer de combo (0.0 a 1.0)
     */
    fun getComboProgress(currentTime: Long): Float {
        if (lastMatchTime == 0L) return 0f
        val elapsed = currentTime - lastMatchTime
        return (1f - (elapsed.toFloat() / COMBO_TIMEOUT_MS)).coerceIn(0f, 1f)
    }
    
    /**
     * Calcula o próximo multiplicador (PG de 2)
     */
    fun getNextMultiplier(): Int {
        return (comboMultiplier * 2).coerceAtMost(MAX_COMBO_MULTIPLIER)
    }
    
    /**
     * Atualiza o combo após um match válido
     */
    fun updateComboOnMatch(currentTime: Long): GameState {
        val newMultiplier = if (isComboActive(currentTime)) {
            getNextMultiplier()
        } else {
            2 // Primeiro match da sequência = x2
        }
        return copy(
            lastMatchTime = currentTime,
            comboMultiplier = newMultiplier,
            comboCount = comboCount + 1
        )
    }
    
    /**
     * Reseta o combo (tempo expirou)
     */
    fun resetCombo(): GameState {
        return copy(
            comboCount = 0,
            comboMultiplier = 1,
            lastMatchTime = 0L
        )
    }
    
    /**
     * Verifica se pode adicionar mais linhas no modo desafio
     */
    fun canAddMoreLines(): Boolean {
        if (gameMode.maxLinesAdd < 0) return true // Infinito
        return linesAdded < gameMode.maxLinesAdd
    }
    
    /**
     * Linhas restantes no modo desafio
     */
    fun getRemainingLines(): Int {
        if (gameMode.maxLinesAdd < 0) return -1 // Infinito
        return (gameMode.maxLinesAdd - linesAdded).coerceAtLeast(0)
    }
    
    /**
     * Incrementa contador de linhas adicionadas
     */
    fun incrementLinesAdded(): GameState {
        return copy(linesAdded = linesAdded + 1)
    }
    
    /**
     * Adiciona pontos ao score (com multiplicador de combo)
     */
    fun addScore(basePoints: Int): GameState {
        val bonusPoints = basePoints * comboMultiplier
        return copy(score = score + bonusPoints)
    }
    
    /**
     * Converte pontos em moedas (com bônus de 20% no modo desafio)
     */
    fun calculateCoinsFromScore(): Int {
        val baseCoins = score / POINTS_PER_COIN
        return if (gameMode == GameMode.CHALLENGE) {
            (baseCoins * (100 + CHALLENGE_BONUS_PERCENT) / 100)
        } else {
            baseCoins
        }
    }
    
    /**
     * Usa uma dica
     */
    fun useHint(): GameState {
        return if (hints > 0) {
            copy(hints = hints - 1)
        } else {
            this
        }
    }

    /**
     * Adiciona dicas (recompensa)
     */
    fun addHint(amount: Int = 1): GameState {
        return copy(hints = hints + amount)
    }
    
    /**
     * Adiciona moedas
     */
    fun addCoins(amount: Int): GameState {
        return copy(coins = coins + amount)
    }
    
    /**
     * Define mensagem temporária
     */
    fun withMessage(msg: String): GameState {
        return copy(message = msg)
    }
    
    /**
     * Limpa mensagem
     */
    fun clearMessage(): GameState {
        return copy(message = null)
    }
    
    /**
     * Reseta o jogo (mantendo moedas e modo)
     */
    fun reset(): GameState {
        return copy(
            board = GameBoard.createEmpty(),
            score = 0,
            comboCount = 0,
            comboMultiplier = 1,
            lastMatchTime = 0L,
            linesAdded = 0,
            selectedCell = null,
            isGameOver = false,
            showVictoryDialog = false,
            message = null
        )
    }
    
    // Retrocompatibilidade
    fun getComboMultiplier(): Float {
        return comboMultiplier.toFloat()
    }
    
    fun incrementCombo(): GameState {
        return updateComboOnMatch(System.currentTimeMillis())
    }
}
