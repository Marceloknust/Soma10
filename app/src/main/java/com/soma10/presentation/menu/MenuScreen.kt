package com.soma10.presentation.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.soma10.domain.model.GameMode
import com.soma10.presentation.theme.GradientEnd
import com.soma10.presentation.theme.GradientStart

/**
 * Tela de menu principal
 */
@Composable
fun MenuScreen(
    onPlayClick: (GameMode) -> Unit,
    onNewGameClick: () -> Unit, // Abre seleção de modo
    onShopClick: () -> Unit,
    onSettingsClick: () -> Unit,
    highScore: Int = 0,
    dailyChallengeCompleted: Boolean = false,
    hasDailyInProgress: Boolean = false,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        GradientStart,
                        GradientEnd
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Logo/Título
            Text(
                text = "SOMA 10",
                style = MaterialTheme.typography.displayLarge,
                fontWeight = FontWeight.Bold,
                fontSize = 64.sp,
                color = Color.White
            )
            
            Text(
                text = "Combine números e desafie sua mente!",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.8f)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Recorde
            if (highScore > 0) {
                Surface(
                    color = Color.White.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Recorde",
                            tint = Color(0xFFFBBF24),
                            modifier = Modifier.size(32.dp)
                        )
                        Column {
                            Text(
                                text = "Recorde",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                            Text(
                                text = highScore.toString(),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Botões
            MenuButton(
                text = "Novo Jogo",
                icon = Icons.Default.PlayArrow,
                onClick = onNewGameClick, // Abre seleção de modo
                isPrimary = true
            )
            
            
            // TODO: Reativar restrição de jogada única após testes
            // text = if (dailyChallengeCompleted) "Desafio Diário ✓" else "Desafio Diário",
            // enabled = !dailyChallengeCompleted
            
            val dailyText = if (dailyChallengeCompleted) "Desafio Diário ✓" 
                           else if (hasDailyInProgress) "Continuar Desafio"
                           else "Desafio Diário"
                           
            MenuButton(
                text = dailyText,
                icon = Icons.Default.DateRange,
                onClick = { onPlayClick(GameMode.DAILY) },
                enabled = true // Temporariamente sempre habilitado para testes
            )
            
            MenuButton(
                text = "Loja",
                icon = Icons.Default.ShoppingCart,
                onClick = onShopClick,
                enabled = true // Agora habilitado!
            )
            
            MenuButton(
                text = "Configurações",
                icon = Icons.Default.Settings,
                onClick = onSettingsClick,
                enabled = true
            )
        }
    }
}

@Composable
private fun MenuButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isPrimary: Boolean = false,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isPrimary) Color.White else Color.White.copy(alpha = 0.2f),
            contentColor = if (isPrimary) GradientStart else Color.White,
            disabledContainerColor = Color.White.copy(alpha = 0.1f),
            disabledContentColor = Color.White.copy(alpha = 0.3f)
        ),
        shape = RoundedCornerShape(16.dp),
        enabled = enabled
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
    }
}
