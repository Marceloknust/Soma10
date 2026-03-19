# Soma 10 - Jogo de Quebra-Cabeça Numérico

## 📱 Sobre o Projeto

**Soma 10** é um jogo de quebra-cabeça numérico para Android onde o jogador combina pares de números para eliminá-los do tabuleiro. Os números podem ser combinados se forem iguais ou se somarem 10.

## 🎮 Mecânicas do Jogo

### Combinações Válidas
- **Números Iguais**: 2-2, 7-7, etc.
- **Soma 10**: 1-9, 3-7, 4-6, etc.

### Regras de Conectividade
Os números podem ser combinados se:
- Estiverem adjacentes (horizontal/vertical/diagonal)
- Estiverem no fim e início de linha (wrap-around)
- Não houver números bloqueando o caminho direto

### Sistema de Pontuação
- Pontuação base: 100 pontos por combinação
- Multiplicador de combo: aumenta 20% a cada combinação consecutiva
- Moedas: convertidas a partir da pontuação final

## 🏗️ Arquitetura

O projeto utiliza **Clean Architecture** com padrão **MVVM**, dividido em 3 camadas:

### Domain Layer (Camada de Domínio)
- **Models**: Entidades de negócio (`GameBoard`, `Cell`, `GameState`)
- **Use Cases**: Lógica de negócio pura
  - `CheckCombinationUseCase`: Valida combinações
  - `FindPathUseCase`: Verifica caminho livre
  - `CalculateScoreUseCase`: Calcula pontuação
  - `FindHintUseCase`: Encontra dicas
  - `AddNewRowUseCase`: Adiciona novas linhas
- **Repository Interfaces**: Contratos para acesso a dados

### Data Layer (Camada de Dados)
- **Local Database**: Room para persistência
- **DAOs**: Acesso ao banco de dados
- **Entities**: Modelos de banco de dados
- **Repository Implementations**: Implementação dos contratos

### Presentation Layer (Camada de Apresentação)
- **ViewModels**: Gerenciamento de estado e lógica de UI
- **Screens**: Telas em Jetpack Compose
- **Components**: Componentes reutilizáveis de UI
- **Theme**: Sistema de design e temas

## 🛠️ Tecnologias Utilizadas

- **Linguagem**: Kotlin
- **UI Framework**: Jetpack Compose
- **Arquitetura**: Clean Architecture + MVVM
- **Banco de Dados**: Room
- **Async**: Kotlin Coroutines
- **DI**: Manual (preparado para Hilt/Koin)
- **Minimum SDK**: 28 (Android 9.0)
- **Target SDK**: 34 (Android 14)

## 📦 Dependências Principais

```kotlin
// Jetpack Compose
implementation("androidx.compose.ui:ui:1.5.4")
implementation("androidx.compose.material3:material3:1.1.2")

// Room Database
implementation("androidx.room:room-runtime:2.6.1")
kapt("androidx.room:room-compiler:2.6.1")

// ViewModel e LiveData
implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.6.2")

// Coroutines
implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
```

## 🚀 Como Executar

### Pré-requisitos
- Android Studio Hedgehog ou superior
- JDK 17
- Android SDK 34
- Emulador ou dispositivo Android 9.0+

### Passos
1. Clone o repositório
2. Abra o projeto no Android Studio
3. Aguarde o Gradle sincronizar
4. Execute o app (Shift + F10)

## 🧪 Testes

```bash
# Testes unitários
./gradlew test

# Testes instrumentados
./gradlew connectedAndroidTest

# Build de debug
./gradlew assembleDebug
```

## 📁 Estrutura de Diretórios

```
app/
├── src/
│   ├── main/
│   │   ├── java/com/soma10/
│   │   │   ├── data/          # Camada de dados
│   │   │   ├── domain/        # Camada de domínio
│   │   │   ├── presentation/  # Camada de apresentação
│   │   │   └── MainActivity.kt
│   │   └── res/
│   └── test/                  # Testes unitários
```

## 🎯 Roadmap

### ✅ Fase 1: MVP (Concluído)
- [x] Implementação do núcleo do jogo
- [x] Sistema de pontuação
- [x] Persistência local
- [x] UI com Jetpack Compose

### 🔄 Fase 2: Features Adicionais
- [ ] Sistema de dicas
- [ ] Animações avançadas
- [ ] Sons e música
- [ ] Loja de itens

### 📅 Fase 3: Online
- [ ] Firebase Integration
- [ ] Desafios diários
- [ ] Ranking global
- [ ] Sincronização de progresso

## 📄 Licença

Este projeto é de código aberto para fins educacionais.

## 👨‍💻 Desenvolvedor

Desenvolvido com ❤️ usando Kotlin e Jetpack Compose por Marcelo Knust
