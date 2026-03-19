package com.soma10.domain.model

/**
 * Representa o tabuleiro completo do jogo
 */
data class GameBoard(
    val rows: Int = 6,
    val columns: Int = 9,
    val cells: List<List<Cell>>,
    val minNumber: Int = 1,
    val maxNumber: Int = 9
) {
    companion object {
        /**
         * Cria um novo tabuleiro com números aleatórios
         */
        fun createRandom(rows: Int = 6, columns: Int = 9): GameBoard {
            val cells = List(rows) { row ->
                List(columns) { col ->
                    Cell(
                        row = row,
                        col = col,
                        value = (1..9).random()
                    )
                }
            }
            return GameBoard(rows = rows, columns = columns, cells = cells)
        }
        
        /**
         * Cria um tabuleiro vazio
         */
        fun createEmpty(rows: Int = 6, columns: Int = 9): GameBoard {
            val cells = List(rows) { row ->
                List(columns) { col ->
                    Cell(row = row, col = col, value = 0)
                }
            }
            return GameBoard(rows = rows, columns = columns, cells = cells)
        }

        /**
         * Cria um tabuleiro para o desafio diário (seed fixa)
         * Inclui casas bloqueadas com 2 níveis de desbloqueio
         */
        fun createDaily(seed: Long, rows: Int = 12, columns: Int = 9, blockedCount: Int = 20): GameBoard {
            val random = java.util.Random(seed)
            
            // Gera todas as posições possíveis
            val allPositions = mutableListOf<Pair<Int, Int>>()
            for (r in 0 until rows) {
                for (c in 0 until columns) {
                    allPositions.add(Pair(r, c))
                }
            }
            
            // Embaralha e seleciona posições para casas bloqueadas
            allPositions.shuffle(random)
            val blockedPositions = allPositions.take(blockedCount).toSet()
            
            val cells = List(rows) { row ->
                List(columns) { col ->
                    val isBlockedPos = Pair(row, col) in blockedPositions
                    Cell(
                        row = row,
                        col = col,
                        // Casas bloqueadas também têm um número (será revelado ao desbloquear)
                        value = random.nextInt(9) + 1,
                        blockLevel = if (isBlockedPos) 2 else 0 // 2 = totalmente bloqueada
                    )
                }
            }
            return GameBoard(rows = rows, columns = columns, cells = cells)
        }
    }
    
    /**
     * Obtém uma célula específica
     */
    fun getCell(row: Int, col: Int): Cell? {
        return cells.getOrNull(row)?.getOrNull(col)
    }
    
    /**
     * Atualiza uma célula específica
     */
    fun updateCell(row: Int, col: Int, update: (Cell) -> Cell): GameBoard {
        val newCells = cells.mapIndexed { r, rowCells ->
            if (r == row) {
                rowCells.mapIndexed { c, cell ->
                    if (c == col) update(cell) else cell
                }
            } else {
                rowCells
            }
        }
        return copy(cells = newCells)
    }
    
    /**
     * Remove células marcadas como matched
     * Na nova regra, elas ficam transparentes até a linha sumir.
     * Então este método não apaga o valor, apenas retorna this.
     * Mantemos o método para compatibilidade se algo chamar, mas ele é "noop" para valores.
     */
    fun removeMatchedCells(): GameBoard = this
    
    /**
     * Reduz o blockLevel das células adjacentes às posições fornecidas
     * Usado quando uma combinação é feita - desbloqueia gradualmente as casas escuras
     */
    fun reduceAdjacentBlockLevels(positions: List<Pair<Int, Int>>): GameBoard {
        val positionsToReduce = mutableSetOf<Pair<Int, Int>>()
        
        // Encontra todas as posições adjacentes às células combinadas
        for ((row, col) in positions) {
            for (dr in -1..1) {
                for (dc in -1..1) {
                    if (dr == 0 && dc == 0) continue
                    val adjRow = row + dr
                    val adjCol = col + dc
                    if (adjRow in 0 until rows && adjCol in 0 until columns) {
                        positionsToReduce.add(Pair(adjRow, adjCol))
                    }
                }
            }
        }
        
        // Reduz o blockLevel das células adjacentes que estão bloqueadas
        val newCells = cells.mapIndexed { rowIndex, rowCells ->
            rowCells.mapIndexed { colIndex, cell ->
                if (Pair(rowIndex, colIndex) in positionsToReduce && cell.blockLevel > 0) {
                    cell.copy(blockLevel = cell.blockLevel - 1)
                } else {
                    cell
                }
            }
        }
        
        return copy(cells = newCells)
    }

    /**
     * Compacta o tabuleiro: Remove linhas que não têm números ativos
     * Linhas que só têm bloqueadas ou matched/vazias são removidas
     */
    fun compact(): GameBoard {
        // Filtra as linhas: Mantém APENAS se tiver pelo menos um número ativo (valor != 0 e !isMatched e !isBlocked)
        val activeRows = cells.filter { row ->
            row.any { it.value != 0 && !it.isMatched && !it.isBlocked }
        }
        
        val newCells = activeRows.mapIndexed { rowIndex, row ->
            row.map { cell -> cell.copy(row = rowIndex) }
        }
        
        return copy(rows = newCells.size.coerceAtLeast(1), cells = if (newCells.isEmpty()) listOf(List(columns) { col -> Cell(0, col, 0) }) else newCells)
    }
    
    /**
     * Adiciona novos números ao final do tabuleiro
     * Os números são inseridos CONTINUANDO de onde o último número parou
     * Regra: Mesma quantidade e valores dos números ativos E bloqueados, ordem aleatória.
     */
    fun addNewRow(): GameBoard {
        // 1. Coleta números existentes ATIVOS (não matched, não zero)
        // INCLUI números de casas bloqueadas também!
        val activeNumbers = cells.flatten()
            .filter { it.value != 0 && !it.isMatched }
            .map { it.value }
            .shuffled()
            
        if (activeNumbers.isEmpty()) return this
        
        // 2. Encontra a posição do último número (valor != 0 ou bloqueada) no tabuleiro
        var lastRow = 0
        var lastCol = -1
        
        for (rowIndex in cells.indices) {
            for (colIndex in cells[rowIndex].indices) {
                val cell = cells[rowIndex][colIndex]
                // Considera tanto números ativos quanto matched (ainda visíveis) e bloqueadas
                if (cell.value != 0 || cell.isBlocked) {
                    lastRow = rowIndex
                    lastCol = colIndex
                }
            }
        }
        
        // 3. Calcula a próxima posição para inserir
        var insertRow = lastRow
        var insertCol = lastCol + 1
        
        // Se ultrapassou a coluna, vai para próxima linha
        if (insertCol >= columns) {
            insertRow++
            insertCol = 0
        }
        
        // 4. Cria cópia mutável do tabuleiro
        val newCellsBoard = cells.map { it.toMutableList() }.toMutableList()
        
        // 5. Insere os novos números continuando da posição encontrada
        var numberIndex = 0
        
        while (numberIndex < activeNumbers.size) {
            // Adiciona nova linha se necessário
            while (insertRow >= newCellsBoard.size) {
                newCellsBoard.add(MutableList(columns) { col -> Cell(newCellsBoard.size, col, 0) })
            }
            
            // Insere o número na posição atual
            newCellsBoard[insertRow][insertCol] = Cell(insertRow, insertCol, activeNumbers[numberIndex])
            numberIndex++
            
            // Avança para próxima posição
            insertCol++
            if (insertCol >= columns) {
                insertCol = 0
                insertRow++
            }
        }
        
        // 6. Converte para listas imutáveis
        val finalCells = newCellsBoard.map { it.toList() }
        
        return copy(rows = finalCells.size, cells = finalCells)
    }
    
    /**
     * Conta quantas células ativas (jogáveis) existem
     * Ignora bloqueadas e matched
     */
    fun countNonEmptyCells(): Int {
        return cells.flatten().count { it.value != 0 && !it.isMatched && !it.isBlocked }
    }
    
    /**
     * Limpa todas as seleções e hints
     */
    fun clearSelections(): GameBoard {
        val newCells = cells.map { row ->
            row.map { cell ->
                cell.copy(isSelected = false, isHinted = false)
            }
        }
        return copy(cells = newCells)
    }

    /**
     * Embaralha os valores das células ativas (não bloqueadas, não matched, valor != 0)
     */
    fun shuffleValues(): GameBoard {
        val activeCells = mutableListOf<Pair<Int, Int>>()
        val activeValues = mutableListOf<Int>()

        cells.forEachIndexed { rowIndex, row ->
            row.forEachIndexed { colIndex, cell ->
                if (cell.value != 0 && !cell.isMatched && !cell.isBlocked) {
                    activeCells.add(Pair(rowIndex, colIndex))
                    activeValues.add(cell.value)
                }
            }
        }

        if (activeCells.isEmpty()) return this

        val shuffled = activeValues.shuffled()
        var board = this
        activeCells.forEachIndexed { index, (row, col) ->
            board = board.updateCell(row, col) { it.copy(value = shuffled[index]) }
        }
        return board
    }

    /**
     * Remove a última linha ativa do tabuleiro
     */
    fun removeBottomRow(): GameBoard {
        if (cells.isEmpty()) return this
        val lastActiveRowIndex = cells.indexOfLast { row ->
            row.any { it.value != 0 && !it.isMatched }
        }
        if (lastActiveRowIndex < 0) return this

        val newCells = cells.mapIndexed { rowIndex, row ->
            if (rowIndex == lastActiveRowIndex) {
                row.map { cell -> cell.copy(value = 0, isMatched = true) }
            } else {
                row
            }
        }
        return copy(cells = newCells).compact()
    }

    /**
     * Remove uma célula específica (para power-up remove_cell)
     */
    fun removeCellAt(row: Int, col: Int): GameBoard {
        return updateCell(row, col) { it.copy(value = 0, isMatched = true) }
    }

    /**
     * Elimina todas as células com o valor especificado (para power-up eliminate_number)
     */
    fun eliminateNumber(targetValue: Int): GameBoard {
        val newCells = cells.map { row ->
            row.map { cell ->
                if (cell.value == targetValue && !cell.isMatched && !cell.isBlocked) {
                    cell.copy(value = 0, isMatched = true)
                } else {
                    cell
                }
            }
        }
        return copy(cells = newCells)
    }
}
