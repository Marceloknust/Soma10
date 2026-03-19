package com.soma10.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.soma10.domain.model.Cell
import com.soma10.domain.model.GameBoard

/**
 * Componente do tabuleiro completo
 */
@Composable
fun BoardComponent(
    board: GameBoard,
    onCellClick: (Cell) -> Unit,
    modifier: Modifier = Modifier,
    isTargetingMode: Boolean = false
) {
    // Calcula tamanho fixo da célula baseado na largura da tela e número de colunas
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp
    val padding = 24.dp // 8dp esquerda + 16dp direita (para scrollbar)
    val spacing = 4.dp * (board.columns - 1)
    val cellSize = (screenWidth - padding - spacing) / board.columns
    
    val listState = rememberLazyListState()
    
    // Verifica se pode rolar (há mais conteúdo)
    val showScrollbar by remember {
        derivedStateOf { listState.canScrollForward || listState.canScrollBackward }
    }
    
    // Calcula a posição do indicador de scroll
    val scrollbarOffsetY by remember {
        derivedStateOf {
            if (board.rows <= 1) 0f
            else {
                val firstVisibleItem = listState.firstVisibleItemIndex
                val scrollFraction = firstVisibleItem.toFloat() / (board.rows - 1).coerceAtLeast(1)
                scrollFraction.coerceIn(0f, 1f)
            }
        }
    }
    
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val maxHeight = this.maxHeight
        val scrollTrackHeight = maxHeight * 0.7f
        val scrollThumbHeight = 40.dp
        val scrollableRange = scrollTrackHeight - scrollThumbHeight
        
        Row(modifier = Modifier.fillMaxSize()) {
            // Tabuleiro
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 8.dp, top = 8.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(board.cells) { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp, alignment = Alignment.Start)
                    ) {
                        row.forEach { cell ->
                            CellComponent(
                                cell = cell,
                                onClick = onCellClick,
                                modifier = Modifier.size(cellSize),
                                isTargetingMode = isTargetingMode
                            )
                        }
                    }
                }
            }
            
            // Barra de rolagem (sempre visível se houver scroll)
            if (showScrollbar) {
                Box(
                    modifier = Modifier
                        .width(8.dp)
                        .fillMaxHeight()
                        .padding(vertical = 16.dp, horizontal = 2.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    // Track (trilha)
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(scrollTrackHeight)
                            .background(Color.Gray.copy(alpha = 0.2f), RoundedCornerShape(2.dp))
                    )
                    
                    // Thumb (indicador)
                    Box(
                        modifier = Modifier
                            .offset(y = scrollableRange * scrollbarOffsetY)
                            .width(4.dp)
                            .height(scrollThumbHeight)
                            .background(Color.Gray.copy(alpha = 0.5f), RoundedCornerShape(2.dp))
                    )
                }
            }
        }
    }
}
