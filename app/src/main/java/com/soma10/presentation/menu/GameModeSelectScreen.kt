package com.soma10.presentation.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.soma10.domain.model.GameMode
import com.soma10.presentation.theme.GradientEnd
import com.soma10.presentation.theme.GradientStart

/**
 * Tela de seleção de modo de jogo (Infinito ou Desafio)
 */
@Composable
fun GameModeSelectScreen(
    onModeSelected: (GameMode) -> Unit,
    onContinueGame: (GameMode) -> Unit, // Continuar jogo em andamento
    onBackClick: () -> Unit,
    hasInfiniteInProgress: Boolean = false, // Tem jogo infinito em andamento?
    hasChallengeInProgress: Boolean = false, // Tem jogo desafio em andamento?
    bestChallengeLevel: Int = 5, // Melhor nível de desafio completado
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(GradientStart, GradientEnd)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Voltar",
                        tint = Color.White
                    )
                }
                
                Text(
                    text = "Escolha o Modo",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = Modifier.width(48.dp)) // Balance
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Modo Infinito
            ModeCard(
                title = "🔄 Modo Infinito",
                description = "Sem limite de linhas adicionadas.\nJogue no seu ritmo e limpe o tabuleiro.",
                reward = "5 moedas por fase",
                color = Color(0xFF4CAF50),
                onClick = { onModeSelected(GameMode.INFINITE) },
                hasGameInProgress = hasInfiniteInProgress,
                onContinue = { onContinueGame(GameMode.INFINITE) }
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Modo Desafio
            ModeCard(
                title = "⚡ Modo Desafio",
                description = "Limite de 5 linhas!\nMais arriscado, mas +20% de moedas!",
                reward = "15 moedas + 20% bônus",
                color = Color(0xFFFF9800),
                onClick = { onModeSelected(GameMode.CHALLENGE) },
                badge = if (bestChallengeLevel < 5) "Nível ${bestChallengeLevel}" else "+20%",
                hasGameInProgress = hasChallengeInProgress,
                onContinue = { onContinueGame(GameMode.CHALLENGE) }
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Se completou com menos linhas, mostra progresso
            if (bestChallengeLevel < 5) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White.copy(alpha = 0.1f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = Color(0xFFFFD700)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Progresso do Desafio",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            for (level in 5 downTo 1) {
                                val isCompleted = level >= bestChallengeLevel
                                val isCurrent = level == bestChallengeLevel
                                
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                if (isCompleted) Color(0xFFFFD700)
                                                else Color.Gray.copy(alpha = 0.5f)
                                            )
                                            .then(
                                                if (isCurrent) Modifier.border(
                                                    2.dp,
                                                    Color.White,
                                                    RoundedCornerShape(8.dp)
                                                ) else Modifier
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "$level",
                                            fontWeight = FontWeight.Bold,
                                            color = if (isCompleted) Color.Black else Color.White
                                        )
                                    }
                                    Text(
                                        text = "${level * 5}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.7f),
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Recompensas aumentam a cada nível!",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.6f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ModeCard(
    title: String,
    description: String,
    reward: String,
    color: Color,
    onClick: () -> Unit,
    badge: String? = null,
    hasGameInProgress: Boolean = false,
    onContinue: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.9f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.9f)
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Surface(
                    color = Color.White.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "🪙 $reward",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Botões de ação
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Botão Novo Jogo
                    Button(
                        onClick = onClick,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = color
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "▶ Novo",
                            fontWeight = FontWeight.Bold
                        )
                    }
                    
                    // Botão Continuar (se houver jogo em andamento)
                    if (hasGameInProgress) {
                        Button(
                            onClick = onContinue,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFFFD700),
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "⏯ Continuar",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
            
            // Badge no canto
            if (badge != null) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp),
                    color = Color(0xFFFFD700),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}
