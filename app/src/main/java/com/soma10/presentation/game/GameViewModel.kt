package com.soma10.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.soma10.domain.model.Cell
import com.soma10.domain.model.GameBoard
import com.soma10.domain.model.GameMode
import com.soma10.domain.model.GameState
import com.soma10.domain.repository.IScoreRepository
import com.soma10.domain.usecase.CalculateScoreUseCase
import com.soma10.domain.usecase.CheckCombinationUseCase
import com.soma10.domain.usecase.FindHintUseCase
import com.soma10.domain.usecase.FindPathUseCase
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel principal do jogo
 */
class GameViewModel(
    private val scoreRepository: IScoreRepository
) : ViewModel() {
    
    // Use Cases
    private val checkCombination = CheckCombinationUseCase()
    private val findPath = FindPathUseCase()
    private val calculateScore = CalculateScoreUseCase()
    private val findHint = FindHintUseCase(checkCombination, findPath)
    
    // Estado do jogo
    private val _gameState = MutableStateFlow(GameState())
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()
    
    // Recorde
    private val _highScore = MutableStateFlow(0)
    val highScore: StateFlow<Int> = _highScore.asStateFlow()
    
    // Desafio diário já completado hoje?
    private val _dailyChallengeCompletedToday = MutableStateFlow(false)
    val dailyChallengeCompletedToday: StateFlow<Boolean> = _dailyChallengeCompletedToday.asStateFlow()
    
    // Status de jogos em andamento
    private val _hasInfiniteInProgress = MutableStateFlow(false)
    val hasInfiniteInProgress: StateFlow<Boolean> = _hasInfiniteInProgress.asStateFlow()
    
    private val _hasChallengeInProgress = MutableStateFlow(false)
    val hasChallengeInProgress: StateFlow<Boolean> = _hasChallengeInProgress.asStateFlow()
    
    // Status do desafio diário em andamento
    private val _hasDailyInProgress = MutableStateFlow(false)
    val hasDailyInProgress: StateFlow<Boolean> = _hasDailyInProgress.asStateFlow()
    
    // Debounce de cliques (50ms)
    private var lastClickTime: Long = 0L
    private val CLICK_DEBOUNCE_MS = 50L
    
    init {
        // Carrega o recorde
        viewModelScope.launch {
            scoreRepository.getHighScore().collect { score ->
                _highScore.value = score
            }
        }
        
        // Verifica se o desafio diário já foi completado hoje
        viewModelScope.launch {
            scoreRepository.getDailyChallengeCompletedDate().collect { dateString ->
                val today = getTodayDateString()
                _dailyChallengeCompletedToday.value = (dateString == today)
            }
        }
        
        // Monitora jogos em andamento
        viewModelScope.launch {
            scoreRepository.hasGameInProgress(GameMode.INFINITE.name).collect { hasGame ->
                _hasInfiniteInProgress.value = hasGame
            }
        }
        
        viewModelScope.launch {
            scoreRepository.hasGameInProgress(GameMode.CHALLENGE.name).collect { hasGame ->
                _hasChallengeInProgress.value = hasGame
            }
        }
        
        viewModelScope.launch {
            scoreRepository.hasGameInProgress(GameMode.DAILY.name).collect { hasGame ->
                _hasDailyInProgress.value = hasGame
            }
        }
    }
    
    /**
     * Retorna a data de hoje no formato YYYYMMDD
     */
    private fun getTodayDateString(): String {
        val calendar = java.util.Calendar.getInstance()
        return "${calendar.get(java.util.Calendar.YEAR)}" +
               "${(calendar.get(java.util.Calendar.MONTH) + 1).toString().padStart(2, '0')}" +
               "${calendar.get(java.util.Calendar.DAY_OF_MONTH).toString().padStart(2, '0')}"
    }
    
    /**
     * Trata o clique em uma célula
     */
    fun onCellClick(cell: Cell) {
        // Debounce: ignora cliques muito rápidos (< 50ms)
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastClickTime < CLICK_DEBOUNCE_MS) return
        lastClickTime = currentTime
        
        val currentState = _gameState.value
        
        // Handle active power-up targeting
        val activePU = currentState.activePowerUp
        if (activePU != null) {
            handlePowerUpTarget(activePU, cell)
            return
        }
        
        // Ignora células vazias ou já combinadas
        if (cell.value == 0 || cell.isMatched) return
        
        val selectedCell = currentState.selectedCell
        
        if (selectedCell == null) {
            // Primeira seleção
            selectCell(cell)
        } else if (selectedCell.row == cell.row && selectedCell.col == cell.col) {
            // Desseleciona a mesma célula
            deselectCell()
        } else {
            // Tenta combinar
            attemptCombination(selectedCell, cell)
        }
    }
    
    /**
     * Seleciona uma célula
     */
    private fun selectCell(cell: Cell) {
        val updatedBoard = _gameState.value.board
            .clearSelections()
            .updateCell(cell.row, cell.col) { it.copy(isSelected = true) }
        
        _gameState.value = _gameState.value.copy(
            board = updatedBoard,
            selectedCell = cell.copy(isSelected = true)
        )
    }
    
    /**
     * Desseleciona célula atual
     */
    private fun deselectCell() {
        val updatedBoard = _gameState.value.board.clearSelections()
        _gameState.value = _gameState.value.copy(
            board = updatedBoard,
            selectedCell = null
        )
    }
    
    /**
     * Tenta fazer uma combinação
     */
    private fun attemptCombination(cell1: Cell, cell2: Cell) {
        val currentState = _gameState.value
        
        // Verifica se é uma combinação válida
        if (!checkCombination(cell1, cell2)) {
            _gameState.value = currentState
                .withMessage("Combinação inválida!")
                .resetCombo()
            deselectCell()
            clearMessageAfterDelay()
            return
        }
        
        // Verifica se há caminho livre
        if (!findPath(currentState.board, cell1, cell2)) {
            _gameState.value = currentState
                .withMessage("Sem caminho livre!")
                .resetCombo()
            deselectCell()
            clearMessageAfterDelay()
            return
        }
        
        // Combinação válida! Processa
        processCombination(cell1, cell2)
    }
    
    /**
     * Processa uma combinação válida
     */
    /**
     * Inicia um novo jogo com o modo especificado
     */
    fun startGame(mode: GameMode) {
        val newBoard = when (mode) {
            GameMode.INFINITE, GameMode.CHALLENGE -> GameBoard.createRandom()
            GameMode.DAILY -> {
                val calendar = java.util.Calendar.getInstance()
                val seed = (calendar.get(java.util.Calendar.YEAR) * 10000 + 
                           (calendar.get(java.util.Calendar.MONTH) + 1) * 100 + 
                           calendar.get(java.util.Calendar.DAY_OF_MONTH)).toLong()
                GameBoard.createDaily(seed)
            }
        }
        
        // Salva estado atual antes de resetar (moedas e hints)
        val currentCoins = _gameState.value.coins
        val currentHints = _gameState.value.hints
        val currentChallengeLevel = _gameState.value.challengeLevel
        
        val message = when (mode) {
            GameMode.INFINITE -> "Modo Infinito Iniciado!"
            GameMode.CHALLENGE -> "Modo Desafio Iniciado! (${mode.maxLinesAdd} linhas)"
            GameMode.DAILY -> "Desafio Diário Iniciado!"
        }
        
        _gameState.value = GameState(
            board = newBoard,
            score = 0,
            coins = currentCoins,
            hints = currentHints,
            comboCount = 0,
            comboMultiplier = 1,
            lastMatchTime = 0L,
            linesAdded = 0,
            challengeLevel = currentChallengeLevel,
            selectedCell = null,
            isGameOver = false,
            showVictoryDialog = false,
            message = message,
            gameMode = mode
        )
        
        clearMessageAfterDelay()
    }

    /**
     * Processa uma combinação válida
     */
    private fun processCombination(cell1: Cell, cell2: Cell) {
        val currentTime = System.currentTimeMillis()
        var currentState = _gameState.value
        
        // Atualiza combo temporal (verifica se está dentro dos 5 segundos)
        currentState = currentState.updateComboOnMatch(currentTime)
        
        // Calcula pontos base
        val basePoints = calculateScore(currentState.comboCount)
        // addScore já aplica o multiplicador
        currentState = currentState.addScore(basePoints)
        
        // Marca células como matched
        var updatedBoard = currentState.board
            .updateCell(cell1.row, cell1.col) { it.copy(isMatched = true, isSelected = false) }
            .updateCell(cell2.row, cell2.col) { it.copy(isMatched = true, isSelected = false) }
        
        // Atualiza estado com animação
        _gameState.value = currentState.copy(
            board = updatedBoard,
            selectedCell = null,
            message = null // Combo agora é visual no indicador de rosca
        )
        
        // Aguarda animação e remove células
        viewModelScope.launch {
            delay(300)
            
            // Reduz o blockLevel das células adjacentes às combinadas (desbloqueia gradualmente)
            val combinedPositions = listOf(
                Pair(cell1.row, cell1.col),
                Pair(cell2.row, cell2.col)
            )
            updatedBoard = updatedBoard.reduceAdjacentBlockLevels(combinedPositions)
            
            updatedBoard = updatedBoard.removeMatchedCells().compact()
            
            // Verifica Vitória no Modo Diário
            if (_gameState.value.gameMode == GameMode.DAILY && updatedBoard.countNonEmptyCells() == 0) {
                 // Ganhou!
                 val finalScore = _gameState.value.score
                 scoreRepository.saveScore(finalScore, _gameState.value.coins)
                 
                 // Salva a data de conclusão do desafio diário
                 scoreRepository.saveDailyChallengeCompletedDate(getTodayDateString())
                 _dailyChallengeCompletedToday.value = true
                 
                 _gameState.value = _gameState.value.copy(
                     board = updatedBoard,
                     gameMode = GameMode.DAILY,
                     isGameOver = true,
                     showDailyCompleteDialog = true,
                     message = null
                 ).addHint(1)
                 
                 return@launch
            }
            
            // Verifica Vitória nos Modos INFINITE ou CHALLENGE
            val mode = _gameState.value.gameMode
            if ((mode == GameMode.INFINITE || mode == GameMode.CHALLENGE) 
                && updatedBoard.countNonEmptyCells() == 0) {
                
                // Calcula moedas ganhas (pontos / 100 + bônus do modo)
                val coinsFromPoints = _gameState.value.calculateCoinsFromScore()
                val modeBonus = mode.coinsReward
                val totalCoins = coinsFromPoints + modeBonus
                
                // Salva pontuação
                val finalScore = _gameState.value.score
                scoreRepository.saveScore(finalScore, _gameState.value.coins + totalCoins)
                
                if (mode == GameMode.INFINITE) {
                    // Modo Infinito: gera novo tabuleiro ANTES de mostrar o dialog
                    val newBoard = GameBoard.createRandom(rows = 6, columns = 9)
                    _gameState.value = _gameState.value.copy(
                        board = newBoard,
                        linesAdded = 0,
                        isGameOver = false,
                        showVictoryDialog = true,
                        message = null
                    ).addCoins(totalCoins)
                } else {
                    // Modo Desafio: mostra dialog sobre tabuleiro limpo
                    _gameState.value = _gameState.value.copy(
                        board = updatedBoard,
                        isGameOver = false,
                        showVictoryDialog = true,
                        message = null
                    ).addCoins(totalCoins)
                }
                
                saveCurrentState()
                
                return@launch
            }
            
            _gameState.value = _gameState.value.copy(board = updatedBoard)
            saveCurrentState() // Salva o progresso
            
            // Verifica se há movimentos disponíveis
            checkForAvailableMoves()
            
            clearMessageAfterDelay()
        }
    }
    
    /**
     * Verifica se há movimentos disponíveis
     */
    private fun checkForAvailableMoves() {
        val currentState = _gameState.value
        
        // Se acabou o jogo, não faz nada
        if (currentState.isGameOver) return
        
        if (!findHint.hasAvailableMoves(currentState.board)) {
            // Sem movimentos, adiciona nova linha
            viewModelScope.launch {
                delay(500)
                addNewRow()
            }
        }
    }
    
    /**
     * Adiciona nova linha ao tabuleiro
     */
    fun addNewRow() {
        if (_gameState.value.isGameOver) return
        
        val currentState = _gameState.value
        
        // Verifica se pode adicionar mais linhas (modo desafio tem limite)
        if (!currentState.canAddMoreLines()) {
            // Game Over no modo desafio!
            _gameState.value = currentState.copy(
                isGameOver = true,
                message = "Game Over! Limite de linhas atingido."
            )
            clearSavedState() // Limpa o save
            return
        }
        
        val updatedBoard = currentState.board.addNewRow()
        val newState = currentState.incrementLinesAdded()
        
        val remainingLines = newState.getRemainingLines()
        val message = if (remainingLines > 0 && currentState.gameMode == GameMode.CHALLENGE) {
            "Linha adicionada! Restam $remainingLines"
        } else {
            "Nova linha adicionada!"
        }
        
        _gameState.value = newState.copy(
            board = updatedBoard,
            message = message
        )
        
        saveCurrentState() // Salva estado
        clearMessageAfterDelay()
    }
    
    /**
     * Usa uma dica
     */
    fun useHint() {
        val currentState = _gameState.value
        
        if (currentState.isGameOver) return // Não usa dica se acabou
        
        if (currentState.hints <= 0) {
            _gameState.value = currentState.withMessage("Sem dicas disponíveis!")
            clearMessageAfterDelay()
            return
        }
        
        val hint = findHint(currentState.board)
        
        if (hint == null) {
            _gameState.value = currentState.withMessage("Nenhum movimento possível!")
            clearMessageAfterDelay()
            return
        }
        
        // Usa a dica e marca as células
        val (cell1, cell2) = hint
        val updatedBoard = currentState.board
            .clearSelections()
            .updateCell(cell1.row, cell1.col) { it.copy(isHinted = true) }
            .updateCell(cell2.row, cell2.col) { it.copy(isHinted = true) }
        
        _gameState.value = currentState
            .useHint()
            .copy(board = updatedBoard)
        
        saveCurrentState() // Salva estado (menos uma dica)
        
        // Remove hint após alguns segundos
        viewModelScope.launch {
            delay(2000)
            val clearedBoard = _gameState.value.board.clearSelections()
            _gameState.value = _gameState.value.copy(board = clearedBoard)
        }
    }
    
    /**
     * Reinicia o jogo
     */
    fun restartGame() {
        // Limpa save do jogo atual antes de reiniciar
        clearSavedState()
        
        viewModelScope.launch {
            // Salva pontuação se for maior que zero
            val currentScore = _gameState.value.score
            if (currentScore > 0) {
                val coins = calculateScore.convertPointsToCoins(currentScore)
                scoreRepository.saveScore(currentScore, coins)
                
                 // Adiciona moedas ao total
                _gameState.value = _gameState.value.addCoins(coins)
            }
            
            // Reinicia usando o modo atual
            startGame(_gameState.value.gameMode)
        }
    }
    
    /**
     * Limpa mensagem após delay
     */
    private fun clearMessageAfterDelay() {
        viewModelScope.launch {
            delay(2000)
            _gameState.value = _gameState.value.clearMessage()
        }
    }
    
    /**
     * Fecha o dialog de vitória do desafio diário
     */
    fun dismissDailyCompleteDialog() {
        _gameState.value = _gameState.value.copy(showDailyCompleteDialog = false)
    }
    
    /**
     * Continua jogando após vitória (novo tabuleiro, mesmo modo)
     */
    fun continueAfterVictory() {
        val currentState = _gameState.value

        if (currentState.gameMode == GameMode.INFINITE) {
            // Modo Infinito: tabuleiro já foi gerado ao detectar vitória
            _gameState.value = currentState.copy(
                showVictoryDialog = false,
                message = "Nova fase iniciada! 🎉"
            )
        } else {
            // Modo Desafio: gera novo tabuleiro agora
            val newBoard = GameBoard.createRandom(rows = 6, columns = 9)
            _gameState.value = currentState.copy(
                board = newBoard,
                linesAdded = 0,
                showVictoryDialog = false,
                message = "Nova fase iniciada! 🎉"
            )
        }

        saveCurrentState()
        clearMessageAfterDelay()
    }
    
    /**
     * Fecha o dialog de vitória e volta ao estado normal
     */
    fun dismissVictoryDialog() {
        _gameState.value = _gameState.value.copy(showVictoryDialog = false)
    }
    
    /**
     * Retorna as moedas calculadas da última vitória
     */
    fun getLastVictoryCoins(): Int {
        return _gameState.value.calculateCoinsFromScore() + _gameState.value.gameMode.coinsReward
    }
    
    /**
     * Compra dicas na loja
     */
    fun purchaseHints(amount: Int, cost: Int) {
        val currentState = _gameState.value
        if (currentState.coins >= cost) {
            _gameState.value = currentState
                .copy(coins = currentState.coins - cost)
                .addHint(amount)
            saveCurrentState() // Salva estado (compra)
        }
    }

    /**
     * Compra um Power-Up e adiciona ao inventário
     */
    fun purchasePowerUp(itemId: String, cost: Int): Boolean {
        val currentState = _gameState.value
        if (currentState.coins >= cost) {
            val currentQty = currentState.inventory[itemId] ?: 0
            val newInventory = currentState.inventory.toMutableMap().apply {
                put(itemId, currentQty + 1)
            }
            
            _gameState.value = currentState.copy(
                coins = currentState.coins - cost,
                inventory = newInventory
            )
            saveCurrentState()
            return true
        }
        return false
    }
    
    /**
     * Gasta moedas (para compras genéricas)
     */
    fun spendCoins(amount: Int): Boolean {
        val currentState = _gameState.value
        return if (currentState.coins >= amount) {
            _gameState.value = currentState.copy(coins = currentState.coins - amount)
            saveCurrentState() // Salva após gastar
            true
        } else {
            false
        }
    }
    
    /**
     * Salva o estado atual do jogo
     */
    private fun saveCurrentState() {
        val currentState = _gameState.value
        // Não salva se o jogo acabou ou se é estado inicial vazio
        if (currentState.isGameOver || currentState.board.cells.isEmpty()) {
            return
        }
        
        viewModelScope.launch {
            val json = com.soma10.domain.state.GameStateSerializer.toJson(currentState)
            scoreRepository.saveGameInProgress(currentState.gameMode.name, json)
        }
    }
    
    /**
     * Limpa o save do jogo atual
     */
    private fun clearSavedState() {
        val mode = _gameState.value.gameMode.name
        viewModelScope.launch {
            scoreRepository.clearGameInProgress(mode)
        }
    }
    
    /**
     * Tenta carregar um jogo salvo
     */
    fun loadSavedGame(mode: GameMode, onSuccess: () -> Unit, onError: () -> Unit) {
        viewModelScope.launch {
            scoreRepository.getGameInProgress(mode.name).collect { json ->
                if (json != null) {
                    val savedState = com.soma10.domain.state.GameStateSerializer.fromJson(json)
                    if (savedState != null) {
                        _gameState.value = savedState
                        onSuccess()
                        return@collect
                    }
                }
                // Se não conseguir carregar ou não existir
                onError()
            }
        }
    }

    /**
     * Usa um power-up ou ativa modo de seleção
     */
    fun usePowerUp(itemId: String) {
        val currentState = _gameState.value
        val count = currentState.inventory[itemId] ?: 0
        if (count <= 0) return

        // Se clicar no mesmo já ativo, desativa
        if (currentState.activePowerUp == itemId) {
            _gameState.value = currentState.copy(activePowerUp = null, message = null)
            return
        }

        when (itemId) {
            "shuffle_board" -> {
                val shuffledBoard = currentState.board.shuffleValues()
                consumePowerUp(itemId)
                _gameState.value = _gameState.value.copy(
                    board = shuffledBoard,
                    message = "Tabuleiro embaralhado! \uD83D\uDD04"
                )
                saveCurrentState()
                clearMessageAfterDelay()
            }
            "clear_line" -> {
                val updatedBoard = currentState.board.removeBottomRow()
                consumePowerUp(itemId)
                _gameState.value = _gameState.value.copy(
                    board = updatedBoard,
                    message = "Linha removida! \uD83D\uDDD1\uFE0F"
                )
                saveCurrentState()
                clearMessageAfterDelay()
                viewModelScope.launch {
                    delay(300)
                    checkBoardStateAfterPowerUp()
                }
            }
            "extra_line" -> {
                if (currentState.gameMode == GameMode.CHALLENGE) {
                    consumePowerUp(itemId)
                    _gameState.value = _gameState.value.copy(
                        linesAdded = maxOf(0, currentState.linesAdded - 1),
                        message = "+1 linha disponível! \u2795"
                    )
                    saveCurrentState()
                    clearMessageAfterDelay()
                } else {
                    _gameState.value = currentState.copy(
                        message = "Disponível apenas no Modo Desafio!"
                    )
                    clearMessageAfterDelay()
                }
            }
            else -> {
                // Modos de seleção: remove_cell, unlock_cell, eliminate_number
                val targetMsg = when (itemId) {
                    "remove_cell" -> "\uD83C\uDFAF Toque na célula para remover"
                    "unlock_cell" -> "\uD83D\uDD13 Toque na célula bloqueada"
                    "eliminate_number" -> "\uD83D\uDD22 Toque em um número para eliminar todos iguais"
                    else -> "Selecione um alvo no tabuleiro"
                }
                _gameState.value = currentState.copy(activePowerUp = itemId, message = targetMsg)
            }
        }
    }

    private fun consumePowerUp(itemId: String) {
         val currentState = _gameState.value
         val currentQty = currentState.inventory[itemId] ?: 0
         if (currentQty > 0) {
             val newInventory = currentState.inventory.toMutableMap().apply {
                 put(itemId, currentQty - 1)
             }
             _gameState.value = currentState.copy(
                 inventory = newInventory,
                 activePowerUp = null,
                 message = null
             )
         }
    }

    /**
     * Processa o alvo selecionado para um power-up ativo (remove_cell, unlock_cell, eliminate_number)
     */
    private fun handlePowerUpTarget(powerUpId: String, cell: Cell) {
        val currentState = _gameState.value

        when (powerUpId) {
            "remove_cell" -> {
                if (cell.value == 0 || cell.isMatched || cell.isBlocked) {
                    _gameState.value = currentState.withMessage("Selecione uma célula válida!")
                    clearMessageAfterDelay()
                    return
                }
                consumePowerUp(powerUpId)
                val updatedBoard = _gameState.value.board
                    .removeCellAt(cell.row, cell.col)
                    .compact()
                _gameState.value = _gameState.value.copy(
                    board = updatedBoard,
                    message = "Célula removida! \uD83C\uDFAF"
                )
                saveCurrentState()
                clearMessageAfterDelay()
                viewModelScope.launch {
                    delay(300)
                    checkBoardStateAfterPowerUp()
                }
            }
            "unlock_cell" -> {
                if (!cell.isBlocked) {
                    _gameState.value = currentState.withMessage("Selecione uma célula bloqueada!")
                    clearMessageAfterDelay()
                    return
                }
                consumePowerUp(powerUpId)
                val updatedBoard = _gameState.value.board.updateCell(cell.row, cell.col) {
                    it.copy(blockLevel = it.blockLevel - 1)
                }
                _gameState.value = _gameState.value.copy(
                    board = updatedBoard,
                    message = "Célula desbloqueada! \uD83D\uDD13"
                )
                saveCurrentState()
                clearMessageAfterDelay()
            }
            "eliminate_number" -> {
                if (cell.value == 0 || cell.isMatched || cell.isBlocked) {
                    _gameState.value = currentState.withMessage("Selecione uma célula com número!")
                    clearMessageAfterDelay()
                    return
                }
                val targetValue = cell.value
                consumePowerUp(powerUpId)
                val updatedBoard = _gameState.value.board
                    .eliminateNumber(targetValue)
                    .compact()
                _gameState.value = _gameState.value.copy(
                    board = updatedBoard,
                    message = "Todos os ${targetValue}s eliminados! \uD83D\uDD22"
                )
                saveCurrentState()
                clearMessageAfterDelay()
                viewModelScope.launch {
                    delay(300)
                    checkBoardStateAfterPowerUp()
                }
            }
            else -> {
                // Power-up desconhecido, desativa
                _gameState.value = currentState.copy(activePowerUp = null, message = null)
            }
        }
    }

    /**
     * Verifica estado do tabuleiro após uso de power-up (vitória ou sem movimentos)
     */
    private fun checkBoardStateAfterPowerUp() {
        val currentState = _gameState.value
        val board = currentState.board

        if (currentState.isGameOver) return

        // Verifica vitória (tabuleiro limpo)
        if (board.countNonEmptyCells() == 0) {
            val mode = currentState.gameMode
            when (mode) {
                GameMode.DAILY -> {
                    viewModelScope.launch {
                        val finalScore = currentState.score
                        scoreRepository.saveScore(finalScore, currentState.coins)
                        scoreRepository.saveDailyChallengeCompletedDate(getTodayDateString())
                        _dailyChallengeCompletedToday.value = true
                    }
                    _gameState.value = currentState.copy(
                        isGameOver = true,
                        showDailyCompleteDialog = true,
                        message = null
                    ).addHint(1)
                }
                else -> {
                    val coinsFromPoints = currentState.calculateCoinsFromScore()
                    val modeBonus = mode.coinsReward
                    val totalCoins = coinsFromPoints + modeBonus

                    viewModelScope.launch {
                        scoreRepository.saveScore(currentState.score, currentState.coins + totalCoins)
                    }

                    if (mode == GameMode.INFINITE) {
                        // Modo Infinito: gera novo tabuleiro antes de mostrar dialog
                        val newBoard = GameBoard.createRandom(rows = 6, columns = 9)
                        _gameState.value = currentState.copy(
                            board = newBoard,
                            linesAdded = 0,
                            showVictoryDialog = true,
                            message = null
                        ).addCoins(totalCoins)
                    } else {
                        _gameState.value = currentState.copy(
                            showVictoryDialog = true,
                            message = null
                        ).addCoins(totalCoins)
                    }
                    saveCurrentState()
                }
            }
            return
        }

        // Verifica se há movimentos disponíveis
        checkForAvailableMoves()
    }
}
