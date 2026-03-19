package com.soma10.domain.model

/**
 * Representa uma célula individual no tabuleiro
 */
data class Cell(
    val row: Int,
    val col: Int,
    val value: Int,
    val isSelected: Boolean = false,
    val isHinted: Boolean = false,
    val isMatched: Boolean = false,
    val blockLevel: Int = 0 // 0 = livre, 1 = parcialmente bloqueada (mostra número), 2 = totalmente bloqueada
) {
    /**
     * Célula está bloqueada (não pode combinar)?
     */
    val isBlocked: Boolean get() = blockLevel > 0
    
    /**
     * Célula está totalmente bloqueada (não mostra número)?
     */
    val isFullyBlocked: Boolean get() = blockLevel >= 2
    
    /**
     * Célula está parcialmente bloqueada (mostra número mas não combina)?
     */
    val isPartiallyBlocked: Boolean get() = blockLevel == 1
    
    /**
     * Verifica se esta célula está adjacente a outra
     * Adjacência inclui horizontal, vertical e diagonal
     */
    fun isAdjacentTo(other: Cell): Boolean {
        val rowDiff = kotlin.math.abs(row - other.row)
        val colDiff = kotlin.math.abs(col - other.col)
        
        // Adjacente se a diferença for no máximo 1 em ambas as direções
        return rowDiff <= 1 && colDiff <= 1 && !(rowDiff == 0 && colDiff == 0)
    }
    
    /**
     * Verifica se esta célula está na mesma linha que outra
     */
    fun isSameRowAs(other: Cell): Boolean = row == other.row
    
    /**
     * Verifica se esta célula está na mesma coluna que outra
     */
    fun isSameColAs(other: Cell): Boolean = col == other.col
}
