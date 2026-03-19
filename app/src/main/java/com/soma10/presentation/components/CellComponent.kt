package com.soma10.presentation.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.soma10.domain.model.Cell
import com.soma10.presentation.theme.*

/**
 * Componente de célula individual do tabuleiro
 */
@Composable
fun CellComponent(
    cell: Cell,
    onClick: (Cell) -> Unit,
    modifier: Modifier = Modifier,
    isTargetingMode: Boolean = false
) {
    // Animação de escala quando selecionada
    val scale by animateFloatAsState(
        targetValue = if (cell.isSelected || cell.isHinted) 1.1f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "cell_scale"
    )
    
    // Animação de fade (transparência) quando matched
    val alpha by animateFloatAsState(
        targetValue = if (cell.isMatched) 0.3f else 1f,
        animationSpec = tween(durationMillis = 300),
        label = "cell_alpha"
    )
    
    // Determina a cor de fundo baseada no nível de bloqueio
    val backgroundColor = when {
        cell.isFullyBlocked -> Color(0xFF1A1A1A) // Totalmente bloqueada - muito escura
        cell.isPartiallyBlocked -> Color(0xFF3D3D3D) // Parcialmente bloqueada - mais clara
        cell.value == 0 -> Color.Transparent
        cell.isSelected -> CellSelected
        cell.isHinted -> CellHinted
        else -> MaterialTheme.colorScheme.surface
    }
    
    // Determina a cor da borda
    val borderColor = when {
        cell.isFullyBlocked -> Color(0xFF0D0D0D) // Borda muito escura
        cell.isPartiallyBlocked -> Color(0xFF555555) // Borda intermediária
        cell.isSelected -> CellSelected
        cell.isHinted -> CellHinted
        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
    }
    
    // Determina a cor do texto
    val textColor = when {
        cell.isFullyBlocked -> Color.Transparent // Não mostra número
        cell.isPartiallyBlocked -> Color(0xFF888888) // Número visível mas desbotado
        else -> MaterialTheme.colorScheme.onSurface
    }
    
    // Configura o modificador de clique (bloqueadas e matched não são clicáveis)
    val clickModifier = if (cell.value != 0 && !cell.isMatched && (!cell.isBlocked || isTargetingMode)) {
        Modifier.clickable { onClick(cell) }
    } else {
        Modifier
    }


    Box(
        modifier = modifier
            .scale(scale)
            .then(clickModifier)
            .alpha(alpha) // Aplica a transparência
            .background(
                color = backgroundColor,
                shape = RoundedCornerShape(8.dp)
            )
            .border(
                width = 2.dp,
                color = borderColor,
                shape = RoundedCornerShape(8.dp)
            )
            .semantics {
                contentDescription = if (cell.value != 0) {
                    "Número ${cell.value}"
                } else {
                    "Célula vazia"
                }
            },
        contentAlignment = Alignment.Center
    ) {
        if (cell.value != 0) {
            Text(
                text = cell.value.toString(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = if (cell.isSelected || cell.isHinted) {
                    Color.White
                } else {
                    textColor
                }
            )
        }
    }
}
