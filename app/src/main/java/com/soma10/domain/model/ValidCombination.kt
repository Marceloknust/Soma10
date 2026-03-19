package com.soma10.domain.model

/**
 * Tipos de combinações válidas no jogo
 */
enum class ValidCombination {
    /**
     * Números iguais (ex: 2-2, 7-7)
     */
    SAME_NUMBER,
    
    /**
     * Números que somam 10 (ex: 1-9, 3-7, 4-6)
     */
    SUM_TO_TEN;
    
    companion object {
        /**
         * Verifica se dois números formam uma combinação válida
         * @return O tipo de combinação ou null se inválida
         */
        fun check(value1: Int, value2: Int): ValidCombination? {
            return when {
                value1 == value2 -> SAME_NUMBER
                value1 + value2 == 10 -> SUM_TO_TEN
                else -> null
            }
        }
    }
}
