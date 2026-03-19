package com.soma10.presentation.shop

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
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
import com.soma10.presentation.theme.GradientEnd
import com.soma10.presentation.theme.GradientStart

/**
 * Itens disponíveis na loja
 */
data class ShopItem(
    val id: String,
    val name: String,
    val description: String,
    val price: Int,
    val icon: String,
    val category: ShopCategory
)

enum class ShopCategory {
    POWER_UPS,
    EXTRAS
}

/**
 * Tela da Loja
 */
@Composable
fun ShopScreen(
    coins: Int,
    onBackClick: () -> Unit,
    onPurchase: (ShopItem) -> Boolean, // Retorna true se compra bem-sucedida
    modifier: Modifier = Modifier
) {
    val shopItems = remember {
        listOf(
            ShopItem(
                id = "remove_cell",
                name = "Remover Célula",
                description = "Remove uma célula específica do tabuleiro",
                price = 25,
                icon = "🎯",
                category = ShopCategory.POWER_UPS
            ),

            ShopItem(
                id = "unlock_cell",
                name = "Desbloquear Célula",
                description = "Remove 1 nível de bloqueio de uma célula",
                price = 40,
                icon = "🔓",
                category = ShopCategory.POWER_UPS
            ),
            ShopItem(
                id = "extra_line",
                name = "Linha Extra",
                description = "+1 linha no Modo Desafio",
                price = 50,
                icon = "➕",
                category = ShopCategory.EXTRAS
            ),
            ShopItem(
                id = "hint_pack",
                name = "Pacote 3 Dicas",
                description = "Adiciona 3 dicas ao seu estoque",
                price = 75,
                icon = "💡",
                category = ShopCategory.EXTRAS
            ),
            ShopItem(
                id = "shuffle_board",
                name = "Embaralhar Tabuleiro",
                description = "Reposiciona números aleatoriamente",
                price = 80,
                icon = "🔄",
                category = ShopCategory.POWER_UPS
            ),
            ShopItem(
                id = "clear_line",
                name = "Limpar Linha",
                description = "Remove uma linha inteira do tabuleiro",
                price = 100,
                icon = "🗑️",
                category = ShopCategory.POWER_UPS
            ),
            ShopItem(
                id = "eliminate_number",
                name = "Eliminar Número",
                description = "Remove todas as células de um número",
                price = 200,
                icon = "🔢",
                category = ShopCategory.POWER_UPS
            )
        )
    }
    
    var purchaseMessage by remember { mutableStateOf<String?>(null) }
    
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
                .padding(16.dp)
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
                    text = "🛒 Loja",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
                
                // Saldo de moedas
                Surface(
                    color = Color(0xFFFFD700).copy(alpha = 0.2f),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "🪙", fontSize = 18.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "$coins",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFFD700)
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Mensagem de compra
            purchaseMessage?.let { message ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (message.contains("Sucesso")) 
                            Color(0xFF4CAF50).copy(alpha = 0.9f)
                        else 
                            Color(0xFFF44336).copy(alpha = 0.9f)
                    )
                ) {
                    Text(
                        text = message,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                }
                
                LaunchedEffect(message) {
                    kotlinx.coroutines.delay(2000)
                    purchaseMessage = null
                }
                
                Spacer(modifier = Modifier.height(12.dp))
            }
            
            // Lista de itens
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(shopItems) { item ->
                    ShopItemCard(
                        item = item,
                        canAfford = coins >= item.price,
                        onPurchase = {
                            val success = onPurchase(item)
                            purchaseMessage = if (success) {
                                "✅ Sucesso! ${item.name} adicionado!"
                            } else {
                                "❌ Moedas insuficientes!"
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ShopItemCard(
    item: ShopItem,
    canAfford: Boolean,
    onPurchase: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (canAfford) 
                MaterialTheme.colorScheme.surface 
            else 
                MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Ícone
            Text(
                text = item.icon,
                fontSize = 32.sp
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            // Info
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
            
            Spacer(modifier = Modifier.width(8.dp))
            
            // Botão de compra
            Button(
                onClick = onPurchase,
                enabled = canAfford,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFFD700),
                    contentColor = Color.Black,
                    disabledContainerColor = Color.Gray,
                    disabledContentColor = Color.White
                ),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "🪙 ${item.price}",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
