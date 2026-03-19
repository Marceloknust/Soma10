package com.soma10.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Barra de Power-Ups — sempre visível, com espaço fixo dedicado
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PowerUpsBar(
    inventory: Map<String, Int>,
    activePowerUp: String?,
    onPowerUpClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val availablePowerUps = inventory.filter { it.value > 0 }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(72.dp)
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f),
                shape = RoundedCornerShape(16.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        if (availablePowerUps.isEmpty()) {
            // Placeholder quando não há power-ups
            Text(
                text = "Sem power-ups — compre na Loja! 🛒",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
                textAlign = TextAlign.Center
            )
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                availablePowerUps.forEach { (id, count) ->
                    Spacer(modifier = Modifier.width(6.dp))
                    PowerUpButton(
                        id = id,
                        count = count,
                        isActive = activePowerUp == id,
                        onClick = { onPowerUpClick(id) }
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PowerUpButton(
    id: String,
    count: Int,
    isActive: Boolean,
    onClick: () -> Unit
) {
    val icon = getPowerUpIcon(id)
    val bgColor by animateColorAsState(
        targetValue = if (isActive) Color(0xFFFFD700) else MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
        label = "pu_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isActive) Color(0xFFFFB300) else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
        label = "pu_border"
    )

    BadgedBox(
        badge = {
            Badge(
                containerColor = if (isActive) Color(0xFFFF6D00) else Color(0xFFFFD700),
                contentColor = Color.Black
            ) {
                Text("$count", fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(bgColor)
                .border(2.dp, borderColor, RoundedCornerShape(12.dp))
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Text(text = icon, fontSize = 22.sp)
        }
    }
}

private fun getPowerUpIcon(id: String): String {
    return when (id) {
        "remove_cell" -> "🎯"
        "unlock_cell" -> "🔓"
        "extra_line" -> "➕"
        "shuffle_board" -> "🔄"
        "clear_line" -> "🗑️"
        "eliminate_number" -> "🔢"
        else -> "❓"
    }
}
