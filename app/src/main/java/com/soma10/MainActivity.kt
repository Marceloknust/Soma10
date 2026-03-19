package com.soma10

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.soma10.data.local.database.GameDatabase
import com.soma10.data.repository.ScoreRepositoryImpl
import com.soma10.data.repository.SettingsRepository
import com.soma10.domain.model.GameMode
import com.soma10.presentation.game.GameScreen
import com.soma10.presentation.game.GameViewModel
import com.soma10.presentation.game.GameViewModelFactory
import com.soma10.presentation.menu.GameModeSelectScreen
import com.soma10.presentation.menu.MenuScreen
import com.soma10.presentation.settings.SettingsScreen
import com.soma10.presentation.settings.SettingsViewModel
import com.soma10.presentation.settings.SettingsViewModelFactory
import com.soma10.presentation.shop.ShopScreen
import com.soma10.presentation.shop.ShopItem
import com.soma10.presentation.theme.Soma10Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Inicializa o banco de dados
        val database = GameDatabase.getDatabase(applicationContext)
        val scoreRepository = ScoreRepositoryImpl(database.scoreDao(), applicationContext)
        val settingsRepository = SettingsRepository(applicationContext)
        
        setContent {
            // Obtém ViewModel de configurações para o tema (scoped to Activity, mas aqui criado dentro do setContent para simplificar)
            // Idealmente seria injetado ou escopo maior, mas ok para este tamanho.
            val settingsViewModel: SettingsViewModel = viewModel(
                factory = SettingsViewModelFactory(settingsRepository, scoreRepository)
            )
            
            val isDarkTheme by settingsViewModel.isDarkTheme.collectAsState()
            
            Soma10Theme(darkTheme = isDarkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Soma10App(
                        scoreRepository = scoreRepository,
                        settingsViewModel = settingsViewModel
                    )
                }
            }
        }
    }
}

@Composable
fun Soma10App(
    scoreRepository: com.soma10.domain.repository.IScoreRepository,
    settingsViewModel: SettingsViewModel
) {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Menu) }
    
    // ViewModel do jogo
    val gameViewModel: GameViewModel = viewModel(
        factory = GameViewModelFactory(scoreRepository)
    )
    
    val highScore by gameViewModel.highScore.collectAsState()
    val dailyChallengeCompleted by gameViewModel.dailyChallengeCompletedToday.collectAsState()
    val gameState by gameViewModel.gameState.collectAsState()
    
    // Estados das configurações
    val isDarkTheme by settingsViewModel.isDarkTheme.collectAsState()
    val isSoundEnabled by settingsViewModel.isSoundEnabled.collectAsState()
    val isVibrationEnabled by settingsViewModel.isVibrationEnabled.collectAsState()
    
    when (currentScreen) {
        Screen.Menu -> {
            MenuScreen(
                onPlayClick = { mode -> 
                    if (mode == GameMode.DAILY) {
                        // Lógica especial para Desafio Diário: Sempre continua se existir
                        if (gameViewModel.hasDailyInProgress.value) {
                             gameViewModel.loadSavedGame(
                                mode = mode,
                                onSuccess = { currentScreen = Screen.Game },
                                onError = { 
                                    gameViewModel.startGame(mode)
                                    currentScreen = Screen.Game 
                                }
                            )
                        } else {
                            gameViewModel.startGame(mode)
                            currentScreen = Screen.Game
                        }
                    } else {
                        // Outros modos (ex: Classic, se ainda usado)
                        gameViewModel.startGame(mode)
                        currentScreen = Screen.Game 
                    }
                },
                onNewGameClick = {
                    currentScreen = Screen.ModeSelect
                },
                onShopClick = {
                    currentScreen = Screen.Shop
                },
                onSettingsClick = {
                    currentScreen = Screen.Settings
                },
                highScore = highScore,
                dailyChallengeCompleted = dailyChallengeCompleted,
                hasDailyInProgress = gameViewModel.hasDailyInProgress.collectAsState().value
            )
        }
        Screen.ModeSelect -> {
            val hasInfinite by gameViewModel.hasInfiniteInProgress.collectAsState()
            val hasChallenge by gameViewModel.hasChallengeInProgress.collectAsState()
            
            GameModeSelectScreen(
                onModeSelected = { mode ->
                    gameViewModel.startGame(mode)
                    currentScreen = Screen.Game
                },
                onContinueGame = { mode ->
                    gameViewModel.loadSavedGame(
                        mode = mode,
                        onSuccess = { currentScreen = Screen.Game },
                        onError = { 
                            // Se falhar, inicia um novo
                            gameViewModel.startGame(mode)
                            currentScreen = Screen.Game 
                        }
                    )
                },
                onBackClick = {
                    currentScreen = Screen.Menu
                },
                hasInfiniteInProgress = hasInfinite,
                hasChallengeInProgress = hasChallenge
            )
        }
        Screen.Settings -> {
            SettingsScreen(
                isDarkTheme = isDarkTheme,
                onDarkThemeChanged = { settingsViewModel.setDarkTheme(it) },
                isSoundEnabled = isSoundEnabled,
                onSoundChanged = { settingsViewModel.setSoundEnabled(it) },
                isVibrationEnabled = isVibrationEnabled,
                onVibrationChanged = { settingsViewModel.setVibrationEnabled(it) },
                onResetProgress = { settingsViewModel.resetProgress() },
                onBackClick = { currentScreen = Screen.Menu }
            )
        }
        Screen.Shop -> {
            ShopScreen(
                coins = gameState.coins,
                onBackClick = {
                    currentScreen = Screen.Menu
                },
                onPurchase = { item ->
                    // Processa compra
                    handleShopPurchase(gameViewModel, item)
                }
            )
        }
        Screen.Game -> {
            GameScreen(
                viewModel = gameViewModel,
                onBackClick = { currentScreen = Screen.Menu }
            )
        }
    }
}

/**
 * Processa a compra de um item da loja
 */
private fun handleShopPurchase(viewModel: GameViewModel, item: ShopItem): Boolean {
    val currentState = viewModel.gameState.value
    
    // Verifica saldo antes de processar
    if (currentState.coins < item.price) {
        return false 
    }
    
    // Processa efeitos específicos
    return when (item.id) {
        "hint_pack" -> {
            viewModel.purchaseHints(3, item.price)
            true
        }
        else -> {
            // Compra power-up e adiciona ao inventário
            viewModel.purchasePowerUp(item.id, item.price)
        }
    }
}

sealed class Screen {
    object Menu : Screen()
    object ModeSelect : Screen()
    object Shop : Screen()
    object Settings : Screen()
    object Game : Screen()
}
