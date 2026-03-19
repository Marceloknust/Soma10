# Passo a Passo e Estado Atual do Projeto "Soma10"

**Data da Última Atualização:** 2026-02-12 (v2)
**Objetivo:** Contexto para continuidade do desenvolvimento.

## 1. Visão Geral
O projeto é um jogo Android nativo (Kotlin + Jetpack Compose) de quebra-cabeça matemático onde o objetivo é selecionar células adjacentes que somem 10. O jogo possui elementos de RPG leve (moedas, loja, power-ups, níveis).

## 2. Estrutura Técnica
- **Linguagem:** Kotlin.
- **UI:** Jetpack Compose (Material3).
- **Arquitetura:** MVVM com Clean Architecture básico.
    - `presentation`: ViewModels, Screens, Components.
    - `domain`: Models, Repository Interfaces, UseCases (pouco usados, lógica focada no ViewModel).
    - `data`: Repository Implementation, Room Database, SharedPreferences.
- **Armazenamento:**
    - `Room`: Histórico de pontuações (`ScoreEntity`).
    - `SharedPreferences`: Estado do jogo atual (JSON serializado do `GameState`), Configurações, Inventário, Moedas Totais.

## 3. Funcionalidades Implementadas

### Mecânica de Jogo (Core)
- **Grid Lógico:** Matriz numérica.
- **Seleção:** Células adjacentes somam 10 -> Explodem -> Células acima caem (gravidade).
- **Adicionar Linhas:** Manualmente ou automático (se limpar tudo?).
- **Lose Condition:** Células atingem o topo.

### Modos de Jogo (`GameMode.kt`)
1.  **Infinito**: Sem limite de linhas novas. Ganha 5 moedas/fase.
2.  **Desafio**: Limite de 5 linhas totais. Ganha 15 moedas + 20% bônus.
3.  **Diário**: Tabuleiro fixo (seed baseada na data). Ganha 10 moedas. Joga-se apenas uma vez por dia (lógica de bloqueio implementada).

### Economia e Pontuação
- **Pontos:** Baseados na soma e combo.
- **Combo Temporal:** Multiplicador dobra (x2, x4...) se fizer matches em < 5 segundos.
- **HUD:** Exibe Timer de Combo (gráfico circular/rosca) na barra superior.
- **Moedas:**
    - 1 Moeda a cada 5.000 pontos.
    - Recompensas fixas por completar "níveis" ou jogar (ajustadas recentemente para serem escassas: 10x menos que o original).

### Loja e Power-Ups
- **Inventário:** Mapa `itemId -> quantidade` salvo no `GameState`.
- **Loja (`ShopScreen`):**
    - Lista única de itens (categorias removidas visualmente).
    - Item "Revelar Par" foi removido.
    - Preços: Originais (e.g., Remover Célula = 25, Eliminar Número = 200).
    - Compra: Verifica saldo -> Deduz moedas -> Adiciona ao inventário.
- **Uso In-Game (`PowerUpsBar`):**
    - Barra exibida acima do botão "Adicionar Linha".
    - Mostra apenas itens com quantidade > 0.
    - Ícones para cada power-up.

### Configurações (`SettingsScreen`)
- Switches para: Tema Escuro, Sons, Vibração.
- **Botão de Reset:** "Resetar Todo o Progresso" (Apaga DB e Prefs, reinicia jogo do zero).

## 4. Modificações Recentes e Estado dos Arquivos

### `GameScreen.kt`
- Layout completamente reorganizado com 4 zonas fixas: HUD → Info Bar → Tabuleiro (weight) → Área Inferior (Power-Ups + Botão).
- Mensagens de feedback agora ficam na barra de info com `AnimatedVisibility`.
- Overlay de "Game Over" adicionado sobre o tabuleiro quando `isGameOver` é true.
- Removidos imports não utilizados (`GradientStart`, `GradientEnd`).
- Adicionado componente `PowerUpsBar` com espaço dedicado fixo.
- Adicionado lógica de Timer Circular para o combo (`LaunchedEffect` calculando progresso).
- Removido indicador de combo central (intrusivo), movido para HUD.
- Corrigido problema de imports.

### `HudComponent.kt`
- **REESCRITO COMPLETAMENTE.** O componente anterior tinha blocos `// ...` e era não-funcional.
- Duas linhas compactas: (1) Menu + Modo de Jogo + Dica/Reiniciar, (2) Score + Moedas + Combo + Linhas Restantes.
- Botão de Menu (🏠 Home) sempre visível em todos os modos.
- Badge do modo de jogo (♾️ Infinito / ⚡ Desafio / 📅 Diário) sempre visível.
- Linhas restantes do Modo Desafio integradas ao HUD (removido da barra de info duplicada).
- Aceita novo parâmetro `linesAdded` para cálculo local de linhas restantes.

### `PowerUpsBar.kt`
- Agora sempre visível com espaço fixo (height = 72dp) — não desaparece quando o inventário está vazio.
- Quando sem itens, mostra placeholder: "Sem power-ups — compre na Loja! 🛒".
- Animação de cor no background e borda dos botões quando ativo.
- Visual melhorado com `border`, `clip` e `animateColorAsState`.
- Corrigido problema de imports.

### `ShopScreen.kt`
- Layout simplificado (removed sections).
- Removido item `reveal_pair`.

### `MainActivity.kt`
- `handleShopPurchase` atualizado para usar método genérico `viewModel.purchasePowerUp`, garantindo que a compra funcione para todos os itens listados.

### `GameViewModel.kt`
- Adicionado `inventory` e `activePowerUp` ao `GameState`.
- Implementado `purchasePowerUp` (deduz moedas, salva inventário).
- Implementado `usePowerUp` (lógica inicial):
    - **Consumo Imediato:** `shuffle`, `clear_line`, `extra_line` chamam `consumePowerUp` (mas a lógica de grid ainda é placeholder).
    - **Modo Seleção:** `remove_cell`, `unlock_cell`, `eliminate_number` ativam estado visual (`activePowerUp = id`).

## 5. O Que Falta / Pendências (Atenção Claude!)

1.  **Lógica Real dos Power-Ups (`GameViewModel`):**
    - ✅ **IMPLEMENTADO.** Todos os 6 power-ups agora funcionam:
        - `shuffle_board`: Reembaralha valores de células ativas (GameBoard.shuffleValues).
        - `clear_line`: Remove última linha ativa (GameBoard.removeBottomRow).
        - `extra_line`: Reduz linesAdded em 1 (Modo Desafio apenas).
        - `remove_cell`: Modo seleção → onCellClick intercepta → GameBoard.removeCellAt.
        - `unlock_cell`: Modo seleção → onCellClick intercepta → reduz blockLevel.
        - `eliminate_number`: Modo seleção → onCellClick intercepta → GameBoard.eliminateNumber.
    - `checkBoardStateAfterPowerUp()` verifica vitória e movimentos após uso.

2.  **Testes de Edge Cases:**
    - Verificar se o reset limpa *realmente* tudo (parece ok, mas vale checar jogos salvos antigos).
    - Verificar comportamento de "Linha Extra" no loop de jogo (se realmente evita Game Over).

3.  **Visual:**
    - Botões de power-up na loja e no jogo precisam de ícones consistentes (já adicionado mapeamento básico).

## 6. Arquivos Chave
- `D:\Porno\gemini\antigravity\scratch\Soma10\app\src\main\java\com\soma10\presentation\game\GameViewModel.kt`: Toda a lógica de jogo.
- `D:\Porno\gemini\antigravity\scratch\Soma10\app\src\main\java\com\soma10\presentation\game\GameScreen.kt`: Interface principal.
- `D:\Porno\gemini\antigravity\scratch\Soma10\app\src\main\java\com\soma10\presentation\components\PowerUpsBar.kt`: Componente de uso de itens.
- `D:\Porno\gemini\antigravity\scratch\Soma10\app\src\main\java\com\soma10\presentation\shop\ShopScreen.kt`: Loja.

---
*Fim do relatório.*
