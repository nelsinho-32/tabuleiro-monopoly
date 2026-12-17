# Documento de Arquitetura e Padroes de Projeto

Este documento descreve as decisoes arquiteturais do projeto **Jogo de Tabuleiro Monopoly**, justificando a aplicacao dos **Padroes de Projeto GoF**, principios **SOLID** e padroes **GRASP**.

## 1. Estrutura em Camadas

- `domain.model`: Entidades e objetos de valor do dominio (`Player`, `Property`, `Board`, `GameMatch`, `DiceRoll`, `LuckCard`, `TradeOffer`, `GameConfig`).
- `domain.pattern.*`: Implementacoes dos padroes GoF (`strategy`, `state`, `factory`, `observer`, `command`).
- `application`: Orquestracao dos casos de uso (`GameEngine`, `MatchContext`, `MatchSummary`).
- `presentation.rest`: Camada web Spring Boot (`GameController`, DTOs e `GlobalExceptionHandler`).

O dominio nao possui dependencias de frameworks web, garantindo baixo acoplamento e testabilidade isolada.

---

## 2. Padroes GoF Aplicados

### 2.1. Strategy (`domain.pattern.strategy`)
- **Problema**: Diferentes tipos de propriedade calculam o aluguel de formas distintas (fixo, progressivo por nivel de melhoria ou proporcional aos dados e quantidade de empresas). Alem disso, o criterio de encerramento pode variar (ultimo jogador solvente ou limite de rodadas).
- **Solucao**:
  - `RentCalculationStrategy` com `FixedRentStrategy`, `UpgradedRentStrategy` e `CompanyRentStrategy`.
  - `VictoryConditionStrategy` com `LastSolventPlayerStrategy` e `MaxRoundsWealthStrategy`.
- **Beneficio**: Permite adicionar novas formulas de aluguel ou regras de vitoria sem alterar `Property` ou `GameEngine` (Principio Aberto/Fechado).

### 2.2. State (`domain.pattern.state`)
- **Problema**: O comportamento de um jogador no inicio do turno muda conforme sua situacao atual (`ATIVO`, `PRESO` ou `FALIDO`). Usar condicionais espalhadas dificultaria a manutencao.
- **Solucao**: Interface `PlayerState` implementada por `ActiveState`, `InPrisonState` e `BankruptState`.
- **Beneficio**: Cada estado encapsula suas regras (`canRollAndMove`, `isSolvent`, `handleBlockedTurn`), eliminando `if/else` complexos.

### 2.3. Factory Method (`domain.pattern.factory`)
- **Problema**: O tabuleiro possui 20 casas heterogeneas (`StartSpace`, `PropertySpace`, `LuckOrSetbackSpace`, `TaxSpace`, `PrisonSpace`, `RestSpace`) com configuracoes especificas.
- **Solucao**: Interface `BoardFactory` e implementacao `DefaultBoardFactory`.
- **Beneficio**: Desacopla a montagem do tabuleiro da classe `Board` e do motor do jogo, permitindo criar tabuleiros tematicos ou reduzidos para testes.

### 2.4. Template Method (`domain.pattern.factory.BoardSpace`)
- **Problema**: Toda casa do tabuleiro compartilha o fluxo basico de registrar a chegada do jogador e, em seguida, aplicar um efeito especifico.
- **Solucao**: `BoardSpace.onLand(GameContext, Player)` e um metodo `final` que publica o evento de movimentacao e delega o comportamento variavel ao metodo abstrato `applyEffect(GameContext, Player)`.
- **Beneficio**: Evita duplicacao da logica de registro de movimento e garante consistencia entre todas as casas.

### 2.5. Command (`domain.pattern.command`)
- **Problema**: As acoes do jogador (lancar dados, comprar propriedade, melhorar, vender, pagar fianca, negociar) possuem validacoes previas e alteram o estado da partida.
- **Solucao**: Interface `GameCommand` implementada por `RollAndMoveCommand`, `BuyPropertyCommand`, `UpgradePropertyCommand`, `SellPropertyToBankCommand`, `PayBailCommand` e `TradeCommand`.
- **Beneficio**: Isola cada caso de uso em uma unidade coesa e facilita extensao de novas acoes sem inflar `GameEngine`.

### 2.6. Observer (`domain.pattern.observer`)
- **Problema**: Diversos eventos ocorrem durante a partida (lancamento de dados, compra, aluguel, falencia) e precisam ser registrados em historico ou logs sem acoplar a regra de negocio a infraestrutura de saida.
- **Solucao**: `GameEventPublisher` notifica instancias de `GameEventListener` (`InMemoryEventHistoryListener`, `ConsoleEventLogger`).
- **Beneficio**: Novos consumidores de eventos (ex.: WebSocket ou auditoria) podem ser adicionados sem modificar o motor do jogo.

### 2.7. Builder (`GameConfig.Builder`, `TradeOffer.Builder`)
- **Problema**: Configuracoes de partida e propostas de negociacao possuem multiplos parametros opcionais.
- **Solucao**: Builders fluentes em `GameConfig` e `TradeOffer`.
- **Beneficio**: Evita construtores telescopicos e melhora a legibilidade na criacao dos objetos.

---

## 3. Principios SOLID

- **SRP (Single Responsibility)**: Cada classe possui responsabilidade unica (ex.: `UpgradedRentStrategy` apenas calcula aluguel; `TradeCommand` apenas valida e executa trocas).
- **OCP (Open/Closed)**: Novas casas (`BoardSpace`), estrategias de aluguel (`RentCalculationStrategy`) e comandos (`GameCommand`) sao adicionados por extensao.
- **LSP (Liskov Substitution)**: Qualquer subclasse de `BoardSpace` ou implementacao de `PlayerState` pode substituir sua abstracao sem quebrar o fluxo da partida.
- **ISP (Interface Segregation)**: Interfaces enxutas e especificas (`Dice`, `GameEventListener`, `GameCommand`, `RentCalculationStrategy`).
- **DIP (Dependency Inversion)**: `BoardSpace` e `GameCommand` dependem da abstracao `GameContext` e nao da implementacao concreta `MatchContext` ou `GameEngine`.

---

## 4. Padroes GRASP

- **Controller**: `GameController` (entrada HTTP) e `GameEngine` (controlador de aplicacao) coordenam as operacoes do sistema.
- **Creator**: `DefaultBoardFactory` cria `BoardSpace` e `Property`; `GameEngine` cria `GameMatch` e `Player`.
- **Information Expert**: `Property` calcula seu valor de liquidacao e delega seu aluguel; `Player` calcula seu patrimonio liquido (`calculateNetWorth`); `Board` calcula avanco e voltas (`calculateMovement`).
- **Polymorphism**: Variacoes de comportamento por tipo de casa, estado do jogador, calculo de aluguel, regra de vitoria e comando sao resolvidas polimorficamente.
- **Low Coupling / High Cohesion**: Separacao clara entre dominio puro, aplicacao e camada REST.
- **Protected Variations**: Interfaces (`BoardFactory`, `VictoryConditionStrategy`, `GameContext`, `Dice`) protegem o sistema contra mudancas nas regras.
