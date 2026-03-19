package com.soma10.domain.usecase

import com.soma10.domain.model.Cell
import com.soma10.domain.model.GameBoard
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * Verifica se existe um caminho livre entre duas células
 * Com MEMOIZAÇÃO para evitar recálculos desnecessários
 */
class FindPathUseCase {
    
    // Cache de resultados: chave = "boardHash_r1c1_r2c2"
    private val pathCache = mutableMapOf<String, Boolean>()
    private var lastBoardHash: Int = 0
    
    /**
     * Limpa o cache quando o tabuleiro muda
     */
    fun clearCache() {
        pathCache.clear()
    }
    
    /**
     * Verifica se existe caminho livre entre duas células
     * Usa cache para evitar recálculos
     */
    operator fun invoke(board: GameBoard, cell1: Cell, cell2: Cell): Boolean {
        // Verifica se o tabuleiro mudou
        val currentBoardHash = board.hashCode()
        if (currentBoardHash != lastBoardHash) {
            clearCache()
            lastBoardHash = currentBoardHash
        }
        
        // Gera chave do cache (normalizada para ordem)
        val key = if (cell1.row < cell2.row || (cell1.row == cell2.row && cell1.col < cell2.col)) {
            "${cell1.row},${cell1.col}_${cell2.row},${cell2.col}"
        } else {
            "${cell2.row},${cell2.col}_${cell1.row},${cell1.col}"
        }
        
        // Retorna do cache se existir
        pathCache[key]?.let { return it }
        
        // Calcula o resultado
        val result = calculatePath(board, cell1, cell2)
        
        // Armazena no cache
        pathCache[key] = result
        
        return result
    }
    
    /**
     * Calcula o caminho (lógica original)
     */
    private fun calculatePath(board: GameBoard, cell1: Cell, cell2: Cell): Boolean {
        // 1. Adjacência direta (física no grid)
        if (cell1.isAdjacentTo(cell2)) return true
        
        // 2. Caminho Vertical (mesma coluna)
        if (cell1.col == cell2.col) {
            if (hasVerticalPath(board, cell1, cell2)) return true
        }

        // 3. Caminho Linear (inclui Horizontal e Wrap-Around)
        // Isso trata o tabuleiro como uma linha única contínua
        if (hasLinearPath(board, cell1, cell2)) return true

        // 4. Caminho Diagonal Estendido
        if (hasDiagonalPath(board, cell1, cell2)) return true
        
        return false
    }

    /**
     * Verifica caminho diagonal estendido (sem obstáculos)
     */
    private fun hasDiagonalPath(board: GameBoard, cell1: Cell, cell2: Cell): Boolean {
        // Verifica se estão na diagonal: |deltaRow| == |deltaCol|
        val diffRow = abs(cell1.row - cell2.row)
        val diffCol = abs(cell1.col - cell2.col)
        
        if (diffRow != diffCol || diffRow == 0) return false
        
        val stepRow = if (cell2.row > cell1.row) 1 else -1
        val stepCol = if (cell2.col > cell1.col) 1 else -1
        
        var currentRow = cell1.row + stepRow
        var currentCol = cell1.col + stepCol
        
        // Percorre as células intermediárias
        while (currentRow != cell2.row) {
            val cell = board.getCell(currentRow, currentCol)
            // Obstáculo se: não for nulo E (tiver valor ativo OU for bloqueada)
            if (cell != null && ((cell.value != 0 && !cell.isMatched) || cell.isBlocked)) {
                return false // Há obstáculo
            }
            
            currentRow += stepRow
            currentCol += stepCol
        }
        
        return true
    }
    
    /**
     * Verifica caminho vertical na mesma coluna (sem obstáculos)
     */
    private fun hasVerticalPath(board: GameBoard, cell1: Cell, cell2: Cell): Boolean {
        val col = cell1.col
        val startRow = min(cell1.row, cell2.row)
        val endRow = max(cell1.row, cell2.row)
        
        // Verifica se há células que bloqueiam o caminho
        for (row in (startRow + 1) until endRow) {
            val cell = board.getCell(row, col)
            if (cell != null && ((cell.value != 0 && !cell.isMatched) || cell.isBlocked)) {
                return false // Há obstáculo
            }
        }
        
        return true
    }
    
    /**
     * Verifica caminho linear (Lendo da esquerda pra direita, linha por linha)
     * Isso cobre:
     * - Mesma linha horizontal
     * - Wrap-around (fim de linha conectando com início da próxima)
     * - Múltiplas linhas vazias entre dois pontos
     */
    private fun hasLinearPath(board: GameBoard, cell1: Cell, cell2: Cell): Boolean {
        // Converte coordenadas para índice linear
        val index1 = cell1.row * board.columns + cell1.col
        val index2 = cell2.row * board.columns + cell2.col
        
        val start = min(index1, index2)
        val end = max(index1, index2)
        
        // Verifica todas as células entre start e end
        for (i in (start + 1) until end) {
            val row = i / board.columns
            val col = i % board.columns
            
            val cell = board.getCell(row, col)
            // Se encontrar obstáculo (número ativo ou bloqueada), bloqueia
            if (cell != null && ((cell.value != 0 && !cell.isMatched) || cell.isBlocked)) {
                return false
            }
        }
        
        return true
    }
}
