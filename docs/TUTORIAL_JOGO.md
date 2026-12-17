# Tutorial do Jogo — Tabuleiro Monopoly

Guia pratico para entender as regras, o funcionamento do tabuleiro e como jogar uma partida completa pela interface web ou pela API REST.

---

## 1. Objetivo do Jogo

Vencer a partida acumulando patrimonio e mantendo-se solvente enquanto seus adversarios vao a falencia — ou, no modo por limite de rodadas, terminar com o **maior patrimonio liquido** (saldo em dinheiro + valor das propriedades e melhorias).

---

## 2. Como Iniciar o Jogo

1. No terminal, dentro da pasta do projeto, execute:
   ```bash
   mvn spring-boot:run
   ```
2. Abra o navegador em:
   ```text
   http://localhost:8080
   ```
3. Na tela inicial (**Nova Partida**):
   - Preencha o **Nome** e o **Personagem** de pelo menos **2 jogadores** (clique em **+ Adicionar Jogador** para incluir mais participantes).
   - Ajuste, se desejar, o **Saldo Inicial** (padrao: R$ 1.500), o **Maximo de Rodadas** e o **Modo de Encerramento**:
     - *Ultimo jogador solvente* (padrao);
     - *Limite de rodadas (maior patrimonio)*.
   - Clique em **Iniciar Partida**.

Todos os jogadores comecam na casa **[0] Ponto de Partida**, com a ordem das jogadas definida no inicio da partida.

---

## 3. Fluxo de um Turno

Na sua vez, o painel direito mostra de quem e o turno e os botoes disponiveis:

1. **Lancar Dados**:
   - Lanca dois dados (de 1 a 6 cada).
   - Seu personagem avanca automaticamente a soma dos dois valores pelo tabuleiro de **20 casas**.
   - Sempre que passar ou parar na casa inicial completando uma volta, voce recebe a recompensa de volta (padrao: R$ 200).
2. **Acao Automatica da Casa**:
   - Ao parar em uma casa, o sistema identifica o tipo dela e executa o efeito correspondente.
3. **Acoes Opcionais do Turno**:
   - **Comprar Propriedade**: habilitado quando voce para em uma propriedade sem dono e possui saldo suficiente.
   - **Melhorar**: nas suas propriedades (Terreno, Bairro ou Estabelecimento Comercial), voce pode investir para subir o nivel (ate o nivel 3) e aumentar o valor do aluguel cobrado dos adversarios.
   - **Vender**: vende uma propriedade de volta ao banco por 50% do valor investido (compra + melhorias) para levantar dinheiro.
   - **Executar Negociacao**: permite propor troca de propriedades e/ou valores em dinheiro com outro jogador, desde que o destinatario concorde com os termos.
4. **Encerrar Turno**:
   - Passa a vez para o proximo jogador solvente.

---

## 4. Casas do Tabuleiro

| Casa | Tipo | O que acontece ao parar nela |
| --- | --- | --- |
| **Ponto de Partida** | `INICIO` | Casa inicial. Completar uma volta por ela concede recompensa financeira. |
| **Terreno / Bairro / Estabelecimento / Empresa** | `PROPRIEDADE` | Se nao tiver dono, pode ser comprada. Se pertencer a outro jogador, cobra aluguel automaticamente. |
| **Sorte ou Reves** | `SORTE_OU_REVES` | Retira uma carta aleatoria do baralho (bonus em dinheiro, multas ou ida direta para a prisao). |
| **Impostos** | `IMPOSTOS` | Cobra automaticamente o valor do imposto para o banco. |
| **Prisao** | `PRISAO` | Envia o jogador para a prisao, bloqueando a movimentacao nos proximos turnos ate cumprir a pena ou pagar fianca. |
| **Descanso** | `DESCANSO` | Nao produz efeitos financeiros; o jogador apenas descansa no turno. |

---

## 5. Tipos de Propriedade e Aluguel

- **Terreno (`TERRENO`)**, **Bairro (`BAIRRO`)** e **Estabelecimento Comercial (`ESTABELECIMENTO_COMERCIAL`)**:
  - Podem ser melhorados ate o nivel 3.
  - A cada melhoria, o aluguel aumenta em 75% sobre o aluguel base.
- **Empresa (`EMPRESA`)**:
  - Nao recebe melhorias de nivel.
  - O aluguel e calculado multiplicando: `aluguel base x soma dos dados x quantidade de empresas do proprietario`.

---

## 6. Prisao e Fianca

Quando um jogador vai para a prisao (`PRESO`):
- Nos turnos seguintes, ao clicar em **Lancar Dados**, ele perde a vez ate cumprir o limite de turnos na prisao (padrao: 2 turnos).
- Se preferir sair imediatamente, no inicio do turno (antes de lancar os dados), clique em **Pagar Fianca** (padrao: R$ 100) para voltar ao estado ativo (`ATIVO`) e jogar normalmente.

---

## 7. Negociacoes entre Jogadores

Na secao **Negociacao** do painel de controle:
1. Selecione o **destinatario** da proposta.
2. Escolha (opcionalmente) uma propriedade sua para ofertar e/ou uma propriedade do outro jogador para solicitar.
3. Informe os valores em dinheiro ofertados ou solicitados.
4. Marque ou desmarque **Destinatario concorda com os termos da negociacao** (a troca so e concluida se ambos concordarem e tiverem saldo/posse validos).
5. Clique em **Executar Negociacao**.

---

## 8. Falencia e Encerramento

- Se um jogador precisar pagar um aluguel, imposto ou carta de reves e nao tiver saldo suficiente:
  - O sistema tenta liquidar suas propriedades automaticamente (50% do valor investido) para cobrir a divida.
  - Se mesmo assim nao houver recursos suficientes, o jogador e declarado **Falido (`FALIDO`)**, devolve suas propriedades ao banco e sai da disputa.
- A partida termina quando restar apenas **1 jogador solvente** ou quando o **limite de rodadas** configurado for atingido.
- Ao final (ou a qualquer momento pelo botao **Ver Resumo**), o jogo exibe o vencedor e a tabela completa de classificacao por patrimonio liquido.

---

## 9. Jogando via API REST (Opcional)

Tambem e possivel jogar enviando requisicoes HTTP para `/api/partidas`:

```bash
curl -X POST http://localhost:8080/api/partidas \
  -H "Content-Type: application/json" \
  -d '{
    "jogadores": [
      { "nome": "Ana", "personagem": "Cartola" },
      { "nome": "Bruno", "personagem": "Carro" }
    ]
  }'
```

Com o `partidaId` retornado, utilize:
- `POST /api/partidas/{partidaId}/lancar`
- `POST /api/partidas/{partidaId}/comprar`
- `POST /api/partidas/{partidaId}/encerrar-turno`
- `GET /api/partidas/{partidaId}/resumo`
