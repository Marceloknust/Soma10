package com.soma10.presentation.game

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.soma10.domain.model.GameMode
import com.soma10.presentation.components.BoardComponent
import com.soma10.presentation.components.DailyChallengeCompleteDialog
import com.soma10.presentation.components.HudComponent
import com.soma10.presentation.components.VictoryDialog
import com.soma10.presentation.components.PowerUpsBar
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

/**
 * Tela principal do jogo
 */
@Composable
fun GameScreen(
    viewModel: GameViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gameState by viewModel.gameState.collectAsState()
    val highScore by viewModel.highScore.collectAsState()

    // Timer para atualizar o progresso do combo
    var comboProgress by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(gameState.lastMatchTime, gameState.comboMultiplier) {
        if (gameState.comboMultiplier > 1) {
            while (isActive) {
                val elapsed = System.currentTimeMillis() - gameState.lastMatchTime
                val total = 5000f
                val remaining = total - elapsed
                comboProgress = (remaining / total).coerceIn(0f, 1f)
                if (remaining <= 0) break
                delay(16)
            }
        } else {
            comboProgress = 0f
        }
    }

    // ═══════════ Dialogs ═══════════
    if (gameState.showDailyCompleteDialog) {
        DailyChallengeCompleteDialog(
            score = gameState.score,
            onBackToMenu = {
                viewModel.dismissDailyCompleteDialog()
                onBackClick()
            }
        )
    }

    if (gameState.showVictoryDialog) {
        VictoryDialog(
            score = gameState.score,
            coinsEarned = viewModel.getLastVictoryCoins(),
            gameMode = gameState.gameMode,
            linesUsed = gameState.linesAdded,
            onContinue = { viewModel.continueAfterVictory() },
            onBackToMenu = {
                viewModel.dismissVictoryDialog()
                onBackClick()
            }
        )
    }

    // ═══════════ Layout Principal ═══════════
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surface
                    )
                )
            )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // ━━━ 1. HUD (topo) ━━━
            HudComponent(
                score = gameState.score,
                coins = gameState.coins,
                hints = gameState.hints,
                comboMultiplier = gameState.comboMultiplier.toFloat(),
                comboProgress = comboProgress,
                gameMode = gameState.gameMode,
                linesAdded = gameState.linesAdded,
                onHintClick = { viewModel.useHint() },
                onRestartClick = { viewModel.restartGame() },
                onBackClick = onBackClick
            )

            // ━━━ 2. Barra de Info: Recorde + Mensagem ativa ━━━
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Recorde
                if (highScore > 0) {
                    Text(
                        text = "🏆 Recorde: $highScore",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                    )
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                // Mensagem de estado (power-up ativo, feedback, etc.)
                AnimatedVisibility(
                    visible = gameState.message != null,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    gameState.message?.let { msg ->
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // ━━━ 3. Tabuleiro (ocupa todo o espaço restante) ━━━
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                BoardComponent(
                    board = gameState.board,
                    onCellClick = { cell -> viewModel.onCellClick(cell) },
                    isTargetingMode = gameState.activePowerUp != null
                )

                // Overlay de Game Over
                if (gameState.isGameOver && !gameState.showDailyCompleteDialog && !gameState.showVictoryDialog) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.5f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Game Over",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Pontuação: ${gameState.score}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.8f)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Button(
                                    onClick = onBackClick,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.error
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Voltar ao Menu", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // ━━━ 4. Área inferior fixa: Power-Ups + Botão ━━━
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
                    )
            ) {
                // Power-Ups (sempre visível — com placeholder se vazio)
                PowerUpsBar(
                    inventory = gameState.inventory,
                    activePowerUp = gameState.activePowerUp,
                    onPowerUpClick = { id -> viewModel.usePowerUp(id) }
                )

                // Botão Adicionar Linha
                val canAddLine = !gameState.isGameOver && gameState.canAddMoreLines()
                Button(
                    onClick = { viewModel.addNewRow() },
                    enabled = canAddLine,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .padding(bottom = 10.dp)
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (gameState.gameMode == GameMode.CHALLENGE) {
                            "Adicionar Linha (${gameState.getRemainingLines()} restantes)"
                        } else {
                            "Adicionar Linha"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
