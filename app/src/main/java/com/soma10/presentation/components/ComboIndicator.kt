package com.soma10.presentation.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.soma10.domain.model.GameState

/**
 * Componente visual do combo em formato de rosca (donut)
 * Mostra o multiplicador atual e o tempo restante para manter o combo
 */
@Composable
fun ComboIndicator(
    gameState: GameState,
    modifier: Modifier = Modifier,
    size: Dp = 70.dp
) {
    var currentTime by remember { mutableLongStateOf(System.currentTimeMillis()) }
    
    // Atualiza o tempo a cada 50ms para animação suave
    LaunchedEffect(gameState.lastMatchTime) {
        if (gameState.lastMatchTime > 0) {
            while (true) {
                currentTime = System.currentTimeMillis()
                kotlinx.coroutines.delay(50)
                
                // Para de atualizar se o combo expirou
                if (!gameState.isComboActive(currentTime)) {
                    break
                }
            }
        }
    }
    
    val progress = gameState.getComboProgress(currentTime)
    val isActive = gameState.isComboActive(currentTime)
    
    // Animação de escala quando o multiplicador muda
    val scale by animateFloatAsState(
        targetValue = if (isActive) 1f else 0.8f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "combo_scale"
    )
    
    // Cores baseadas no multiplicador
    val comboColor = when {
        gameState.comboMultiplier >= 32 -> Color(0xFFFF4500) // Laranja forte
        gameState.comboMultiplier >= 16 -> Color(0xFFFFD700) // Dourado
        gameState.comboMultiplier >= 8 -> Color(0xFF9932CC) // Roxo
        gameState.comboMultiplier >= 4 -> Color(0xFF4169E1) // Azul
        gameState.comboMultiplier >= 2 -> Color(0xFF32CD32) // Verde
        else -> Color.Gray
    }
    
    // Animação de pulso para multiplicadores altos
    val pulseAnimation by rememberInfiniteTransition(label = "pulse").animateFloat(
        initialValue = 1f,
        targetValue = if (gameState.comboMultiplier >= 8) 1.1f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(500),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_anim"
    )
    
    if (gameState.comboMultiplier > 1 || isActive) {
        Box(
            modifier = modifier
                .size(size * scale * pulseAnimation),
            contentAlignment = Alignment.Center
        ) {
            // Fundo da rosca (cinza)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 8.dp.toPx()
                val radius = (this.size.minDimension - strokeWidth) / 2
                
                drawArc(
                    color = Color.Gray.copy(alpha = 0.3f),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(
                        (this.size.width - radius * 2) / 2,
                        (this.size.height - radius * 2) / 2
                    ),
                    size = Size(radius * 2, radius * 2),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
                
                // Arco de progresso (colorido)
                if (progress > 0) {
                    drawArc(
                        color = comboColor,
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        topLeft = Offset(
                            (this.size.width - radius * 2) / 2,
                            (this.size.height - radius * 2) / 2
                        ),
                        size = Size(radius * 2, radius * 2),
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
            }
            
            // Texto do multiplicador no centro
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "x${gameState.comboMultiplier}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = comboColor
                )
                if (isActive) {
                    Text(
                        text = "${(progress * 5).toInt()}s",
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 10.sp,
                        color = Color.Gray
                    )
                }
            }
        }
    }
}
