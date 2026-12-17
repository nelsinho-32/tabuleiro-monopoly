# Jogo de Tabuleiro inspirado no Monopoly

Aplicacao digital inspirada no classico Monopoly desenvolvida em **Java 21+**, **Spring Boot**, **Maven** e **JUnit 5**, com foco na aplicacao pratica de **Padroes de Projeto GoF**, principios **SOLID** e padroes **GRASP**.

## Funcionalidades

- Partidas com 2 ou mais jogadores (nome, personagem, saldo inicial e posicao no tabuleiro).
- Tabuleiro com 20 casas: **Inicio**, **Propriedades** (`TERRENO`, `BAIRRO`, `ESTABELECIMENTO_COMERCIAL`, `EMPRESA`), **Sorte ou Reves**, **Impostos**, **Prisao** e **Descanso**.
- Lancamento de dois dados, movimentacao automatica e recompensa ao completar uma volta.
- Compra, melhoria de nivel (quando aplicavel), venda ao banco e cobranca de aluguel dinamica.
- Negociacao de propriedades e valores entre jogadores mediante aceite mutuo.
- Liquidacao de ativos, falencia automatica, encerramento configuravel e resumo final com classificacao por patrimonio.
- Interface web interativa em `http://localhost:8080` e API REST em `/api/partidas`.

## Pre-requisitos

- **Java JDK 21+** (testado com JDK 25)
- **Apache Maven 3.9+**

## Instalacao e Execucao

1. Clone o repositorio:
```bash
git clone https://github.com/nelsinho-32/tabuleiro-monopoly.git
cd tabuleiro-monopoly
```

2. Execute os testes automatizados:
```bash
mvn test
```

3. Inicie a aplicacao Spring Boot:
```bash
mvn spring-boot:run
```

4. Acesse no navegador:
- Interface visual do jogo: `http://localhost:8080`
- Verificacao de saude da API: `http://localhost:8080/api/partidas/saude`

## Principais Endpoints REST

| Metodo | Rota | Descricao |
| --- | --- | --- |
| `POST` | `/api/partidas` | Cria uma nova partida |
| `GET` | `/api/partidas/{partidaId}` | Consulta o estado atual da partida |
| `POST` | `/api/partidas/{partidaId}/lancar` | Lanca os dados e executa a casa de destino |
| `POST` | `/api/partidas/{partidaId}/comprar` | Compra a propriedade pendente do turno |
| `POST` | `/api/partidas/{partidaId}/propriedades/{propriedadeId}/melhorar` | Melhora o nivel da propriedade |
| `POST` | `/api/partidas/{partidaId}/propriedades/{propriedadeId}/vender` | Vende a propriedade ao banco |
| `POST` | `/api/partidas/{partidaId}/fianca` | Paga fianca para sair da prisao |
| `POST` | `/api/partidas/{partidaId}/negociar` | Executa negociacao entre jogadores |
| `POST` | `/api/partidas/{partidaId}/encerrar-turno` | Avanca para o proximo jogador |
| `GET` | `/api/partidas/{partidaId}/resumo` | Retorna o resumo final e classificacao |

## Documentacao

- Tutorial completo de como jogar: [`docs/TUTORIAL_JOGO.md`](docs/TUTORIAL_JOGO.md)
- Justificativa dos padroes GoF, principios SOLID e padroes GRASP: [`docs/PADROES_DE_PROJETO.md`](docs/PADROES_DE_PROJETO.md)
