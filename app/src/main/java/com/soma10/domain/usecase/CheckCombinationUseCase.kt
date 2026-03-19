package com.soma10.domain.usecase

import com.soma10.domain.model.Cell
import com.soma10.domain.model.ValidCombination

/**
 * Verifica se duas células podem ser combinadas
 */
class CheckCombinationUseCase {
    
    /**
     * Verifica se a combinação é válida
     * @return true se as células podem ser combinadas
     */
    operator fun invoke(cell1: Cell, cell2: Cell): Boolean {
        // Não pode combinar a mesma célula
        if (cell1.row == cell2.row && cell1.col == cell2.col) {
            return false
        }
        
        // Ambas devem ter valores não-zero
        if (cell1.value == 0 || cell2.value == 0) {
            return false
        }
        
        // Verifica se os valores formam uma combinação válida
        val combination = ValidCombination.check(cell1.value, cell2.value)
        
        return combination != null
    }
    
    /**
     * Retorna o tipo de combinação se válida
     */
    fun getCombinationType(cell1: Cell, cell2: Cell): ValidCombination? {
        if (!invoke(cell1, cell2)) return null
        return ValidCombination.check(cell1.value, cell2.value)
    }
}
