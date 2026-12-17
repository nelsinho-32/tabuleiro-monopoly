# Documento de Arquitetura e Padroes de Projeto

Este documento descreve as decisoes arquiteturais do projeto **Jogo de Tabuleiro Monopoly**, justificando a aplicacao dos **Padroes de Projeto GoF**, principios **SOLID** e padroes **GRASP**.

## 1. Estrutura em Camadas

- `dominio.modelo`: Entidades e objetos de valor do dominio (`Jogador`, `Propriedade`, `Tabuleiro`, `Partida`, `ResultadoDados`, `CartaSorte`, `PropostaNegociacao`, `ConfiguracaoJogo`).
- `dominio.padrao.*`: Implementacoes dos padroes GoF (`strategy`, `state`, `factory`, `observer`, `command`).
- `aplicacao`: Orquestracao dos casos de uso (`MotorJogo`, `ContextoPartida`, `ResumoPartida`).
- `apresentacao.rest`: Camada web Spring Boot (`ControladorJogo`, DTOs e `TratadorGlobalExcecoes`).

O dominio nao possui dependencias de frameworks web, garantindo baixo acoplamento e testabilidade isolada.

---

## 2. Padroes GoF Aplicados

### 2.1. Strategy (`dominio.padrao.strategy`)
- **Problema**: Diferentes tipos de propriedade calculam o aluguel de formas distintas (fixo, progressivo por nivel de melhoria ou proporcional aos dados e quantidade de empresas). Alem disso, o criterio de encerramento pode variar (ultimo jogador solvente ou limite de rodadas).
- **Solucao**:
  - `EstrategiaCalculoAluguel` com `AluguelFixoStrategy`, `AluguelMelhoradoStrategy` e `AluguelEmpresaStrategy`.
  - `EstrategiaCondicaoVitoria` com `UltimoSolventeStrategy` e `LimiteRodadasPatrimonioStrategy`.
- **Beneficio**: Permite adicionar novas formulas de aluguel ou regras de vitoria sem alterar `Propriedade` ou `MotorJogo` (Principio Aberto/Fechado).

### 2.2. State (`dominio.padrao.state`)
- **Problema**: O comportamento de um jogador no inicio do turno muda conforme sua situacao atual (`ATIVO`, `PRESO` ou `FALIDO`). Usar condicionais espalhadas dificultaria a manutencao.
- **Solucao**: Interface `EstadoJogador` implementada por `EstadoAtivo`, `EstadoPreso` e `EstadoFalido`.
- **Beneficio**: Cada estado encapsula suas regras (`podeLancarEMover`, `isSolvente`, `tratarTurnoBloqueado`), eliminando `if/else` complexos.

### 2.3. Factory Method (`dominio.padrao.factory`)
- **Problema**: O tabuleiro possui 20 casas heterogeneas (`CasaInicio`, `CasaPropriedade`, `CasaSorteOuReves`, `CasaImpostos`, `CasaPrisao`, `CasaDescanso`) com configuracoes especificas.
- **Solucao**: Interface `FabricaTabuleiro` e implementacao `FabricaTabuleiroPadrao`.
- **Beneficio**: Desacopla a montagem do tabuleiro da classe `Tabuleiro` e do motor do jogo, permitindo criar tabuleiros tematicos ou reduzidos para testes.

### 2.4. Template Method (`dominio.padrao.factory.CasaTabuleiro`)
- **Problema**: Toda casa do tabuleiro compartilha o fluxo basico de registrar a chegada do jogador e, em seguida, aplicar um efeito especifico.
- **Solucao**: `CasaTabuleiro.aoCair(ContextoJogo, Jogador)` e um metodo `final` que publica o evento de movimentacao e delega o comportamento variavel ao metodo abstrato `aplicarEfeito(ContextoJogo, Jogador)`.
- **Beneficio**: Evita duplicacao da logica de registro de movimento e garante consistencia entre todas as casas.

### 2.5. Command (`dominio.padrao.command`)
- **Problema**: As acoes do jogador (lancar dados, comprar propriedade, melhorar, vender, pagar fianca, negociar) possuem validacoes previas e alteram o estado da partida.
- **Solucao**: Interface `ComandoJogo` implementada por `LancarEMoverComando`, `ComprarPropriedadeComando`, `MelhorarPropriedadeComando`, `VenderPropriedadeBancoComando`, `PagarFiancaComando` e `NegociarComando`.
- **Beneficio**: Isola cada caso de uso em uma unidade coesa e facilita extensao de novas acoes sem inflar `MotorJogo`.

### 2.6. Observer (`dominio.padrao.observer`)
- **Problema**: Diversos eventos ocorrem durante a partida (lancamento de dados, compra, aluguel, falencia) e precisam ser registrados em historico ou logs sem acoplar a regra de negocio a infraestrutura de saida.
- **Solucao**: `PublicadorEventosJogo` notifica instancias de `OuvinteEventoJogo` (`HistoricoEventosMemoria`, `RegistradorConsoleEventos`).
- **Beneficio**: Novos consumidores de eventos (ex.: WebSocket ou auditoria) podem ser adicionados sem modificar o motor do jogo.

### 2.7. Builder (`ConfiguracaoJogo.Construtor`, `PropostaNegociacao.Construtor`)
- **Problema**: Configuracoes de partida e propostas de negociacao possuem multiplos parametros opcionais.
- **Solucao**: Construtores fluentes (Builder) em `ConfiguracaoJogo` e `PropostaNegociacao`.
- **Beneficio**: Evita construtores telescopicos e melhora a legibilidade na criacao dos objetos.

---

## 3. Principios SOLID

- **SRP (Single Responsibility)**: Cada classe possui responsabilidade unica (ex.: `AluguelMelhoradoStrategy` apenas calcula aluguel; `NegociarComando` apenas valida e executa trocas).
- **OCP (Open/Closed)**: Novas casas (`CasaTabuleiro`), estrategias de aluguel (`EstrategiaCalculoAluguel`) e comandos (`ComandoJogo`) sao adicionados por extensao.
- **LSP (Liskov Substitution)**: Qualquer subclasse de `CasaTabuleiro` ou implementacao de `EstadoJogador` pode substituir sua abstracao sem quebrar o fluxo da partida.
- **ISP (Interface Segregation)**: Interfaces enxutas e especificas (`Dados`, `OuvinteEventoJogo`, `ComandoJogo`, `EstrategiaCalculoAluguel`).
- **DIP (Dependency Inversion)**: `CasaTabuleiro` e `ComandoJogo` dependem da abstracao `ContextoJogo` e nao da implementacao concreta `ContextoPartida` ou `MotorJogo`.

---

## 4. Padroes GRASP

- **Controller**: `ControladorJogo` (entrada HTTP) e `MotorJogo` (controlador de aplicacao) coordenam as operacoes do sistema.
- **Creator**: `FabricaTabuleiroPadrao` cria `CasaTabuleiro` e `Propriedade`; `MotorJogo` cria `Partida` e `Jogador`.
- **Information Expert**: `Propriedade` calcula seu valor de liquidacao (`obterValorLiquidacao`) e delega seu aluguel; `Jogador` calcula seu patrimonio liquido (`calcularPatrimonioLiquido`); `Tabuleiro` calcula avanco e voltas (`calcularMovimento`).
- **Polymorphism**: Variacoes de comportamento por tipo de casa, estado do jogador, calculo de aluguel, regra de vitoria e comando sao resolvidas polimorficamente.
- **Low Coupling / High Cohesion**: Separacao clara entre dominio puro, aplicacao e camada REST.
- **Protected Variations**: Interfaces (`FabricaTabuleiro`, `EstrategiaCondicaoVitoria`, `ContextoJogo`, `Dados`) protegem o sistema contra mudancas nas regras.
