package com.soma10.domain.usecase

/**
 * Calcula a pontuação com base no combo atual
 */
class CalculateScoreUseCase {
    
    companion object {
        private const val BASE_POINTS = 100
        private const val COMBO_MULTIPLIER_INCREMENT = 0.2f
    }
    
    /**
     * Calcula pontos para uma combinação
     * @param comboCount Número de combos consecutivos
     * @return Pontos calculados
     */
    operator fun invoke(comboCount: Int): Int {
        val multiplier = 1.0f + (comboCount * COMBO_MULTIPLIER_INCREMENT)
        return (BASE_POINTS * multiplier).toInt()
    }
    
    /**
     * Converte pontos em moedas
     * @param points Pontos totais
     * @return Moedas (1 moeda a cada 1000 pontos)
     */
    fun convertPointsToCoins(points: Int): Int {
        return points / 1000
    }
}
