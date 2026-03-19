package com.soma10.domain.usecase

import com.soma10.domain.model.Cell
import com.soma10.domain.model.GameBoard

/**
 * Encontra uma dica (par válido) no tabuleiro
 */
class FindHintUseCase(
    private val checkCombination: CheckCombinationUseCase,
    private val findPath: FindPathUseCase
) {
    
    /**
     * Encontra um par válido de células
     * @return Par de células ou null se não houver movimentos
     */
    operator fun invoke(board: GameBoard): Pair<Cell, Cell>? {
        val nonEmptyCells = board.cells.flatten().filter { it.value != 0 && !it.isMatched && !it.isBlocked }
        
        // Tenta encontrar qualquer par válido
        for (i in nonEmptyCells.indices) {
            for (j in (i + 1) until nonEmptyCells.size) {
                val cell1 = nonEmptyCells[i]
                val cell2 = nonEmptyCells[j]
                
                // Verifica se é uma combinação válida
                if (checkCombination(cell1, cell2)) {
                    // Verifica se há caminho livre
                    if (findPath(board, cell1, cell2)) {
                        return Pair(cell1, cell2)
                    }
                }
            }
        }
        
        return null
    }
    
    /**
     * Verifica se existem movimentos possíveis
     */
    fun hasAvailableMoves(board: GameBoard): Boolean {
        return invoke(board) != null
    }
}
