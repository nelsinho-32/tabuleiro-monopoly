package br.com.monopoly.application;

import br.com.monopoly.domain.model.Board;
import br.com.monopoly.domain.model.Dice;
import br.com.monopoly.domain.model.DiceRoll;
import br.com.monopoly.domain.model.GameConfig;
import br.com.monopoly.domain.model.GameEventType;
import br.com.monopoly.domain.model.GameMatch;
import br.com.monopoly.domain.model.LuckCard;
import br.com.monopoly.domain.model.LuckCardDeck;
import br.com.monopoly.domain.model.Player;
import br.com.monopoly.domain.model.Property;
import br.com.monopoly.domain.model.PropertyType;
import br.com.monopoly.domain.pattern.command.CommandResult;
import br.com.monopoly.domain.pattern.factory.BoardFactory;
import br.com.monopoly.domain.pattern.factory.BoardSpace;
import br.com.monopoly.domain.pattern.factory.LuckOrSetbackSpace;
import br.com.monopoly.domain.pattern.factory.PrisonSpace;
import br.com.monopoly.domain.pattern.factory.PropertySpace;
import br.com.monopoly.domain.pattern.factory.RestSpace;
import br.com.monopoly.domain.pattern.factory.StartSpace;
import br.com.monopoly.domain.pattern.factory.TaxSpace;
import br.com.monopoly.domain.pattern.state.ActiveState;
import br.com.monopoly.domain.pattern.state.BankruptState;
import br.com.monopoly.domain.pattern.state.InPrisonState;
import br.com.monopoly.domain.pattern.strategy.CompanyRentStrategy;
import br.com.monopoly.domain.pattern.strategy.MaxRoundsWealthStrategy;
import br.com.monopoly.domain.pattern.strategy.UpgradedRentStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Queue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameEngineTest {

    private GameEngine engine;

    @BeforeEach
    void setUp() {
        engine = new GameEngine();
    }

    @Test
    void shouldRequireAtLeastTwoPlayers() {
        List<GameEngine.PlayerInput> onePlayer = List.of(new GameEngine.PlayerInput("Ana", "Cartola"));
        assertThrows(IllegalArgumentException.class, () ->
                engine.createMatch(onePlayer, null, null, null, null, false)
        );
    }

    @Test
    void shouldInitializePlayersAtStartWithInitialBalance() {
        GameConfig config = GameConfig.builder()
                .initialBalance(new BigDecimal("1500"))
                .build();
        GameMatch match = engine.createMatch(
                List.of(
                        new GameEngine.PlayerInput("Ana", "Cartola"),
                        new GameEngine.PlayerInput("Bruno", "Carro")
                ),
                config,
                null,
                fixedDice(new DiceRoll(1, 2)),
                null,
                false
        );

        assertEquals(2, match.getPlayers().size());
        assertEquals(0, match.getPlayers().get(0).getPosition());
        assertEquals(0, match.getPlayers().get(1).getPosition());
        assertEquals(new BigDecimal("1500"), match.getPlayers().get(0).getBalance());
        assertEquals("Ana", match.getCurrentPlayer().getName());
    }

    @Test
    void shouldAwardLapRewardWhenCompletingBoardLoop() {
        BoardFactory smallBoard = () -> new Board(List.of(
                new StartSpace(0, "Inicio"),
                new RestSpace(1, "Descanso 1"),
                new RestSpace(2, "Descanso 2"),
                new RestSpace(3, "Descanso 3")
        ));
        GameConfig config = GameConfig.builder()
                .initialBalance(new BigDecimal("1000"))
                .lapReward(new BigDecimal("200"))
                .build();
        GameMatch match = engine.createMatch(
                twoPlayers(),
                config,
                smallBoard,
                fixedDice(new DiceRoll(2, 3)),
                null,
                false
        );

        engine.rollAndMove(match.getId());

        Player ana = match.getPlayers().get(0);
        assertEquals(1, ana.getPosition());
        assertEquals(new BigDecimal("1200"), ana.getBalance());
    }

    @Test
    void shouldBuyUpgradeAndChargeRentOnProperty() {
        Property terreno = new Property(
                "Terreno Central",
                PropertyType.TERRENO,
                new BigDecimal("200"),
                new BigDecimal("100"),
                new BigDecimal("100"),
                3,
                true,
                new UpgradedRentStrategy()
        );
        BoardFactory boardFactory = () -> new Board(List.of(
                new StartSpace(0, "Inicio"),
                new PropertySpace(1, terreno),
                new RestSpace(2, "Descanso")
        ));
        GameMatch match = engine.createMatch(
                twoPlayers(),
                GameConfig.builder().initialBalance(new BigDecimal("1000")).build(),
                boardFactory,
                fixedDice(new DiceRoll(1, 0), new DiceRoll(1, 0)),
                null,
                false
        );

        engine.rollAndMove(match.getId());
        CommandResult buyResult = engine.buyPendingProperty(match.getId());
        assertTrue(buyResult.success());

        CommandResult upgradeResult = engine.upgradeProperty(match.getId(), terreno.getId());
        assertTrue(upgradeResult.success());
        assertEquals(1, terreno.getUpgradeLevel());

        Player ana = match.getPlayers().get(0);
        assertEquals(new BigDecimal("700"), ana.getBalance());

        engine.endTurn(match.getId());
        engine.rollAndMove(match.getId());

        Player bruno = match.getPlayers().get(1);
        assertEquals(new BigDecimal("825.00"), bruno.getBalance());
        assertEquals(new BigDecimal("875.00"), ana.getBalance());
    }

    @Test
    void shouldCalculateCompanyRentBasedOnDiceRollAndOwnedCompanies() {
        Property comp1 = new Property(
                "Energia",
                PropertyType.EMPRESA,
                new BigDecimal("200"),
                new BigDecimal("10"),
                BigDecimal.ZERO,
                0,
                true,
                new CompanyRentStrategy()
        );
        Property comp2 = new Property(
                "Agua",
                PropertyType.EMPRESA,
                new BigDecimal("200"),
                new BigDecimal("10"),
                BigDecimal.ZERO,
                0,
                true,
                new CompanyRentStrategy()
        );
        BoardFactory boardFactory = () -> new Board(List.of(
                new StartSpace(0, "Inicio"),
                new PropertySpace(1, comp1),
                new PropertySpace(2, comp2),
                new RestSpace(3, "Descanso")
        ));
        GameMatch match = engine.createMatch(
                twoPlayers(),
                GameConfig.builder().initialBalance(new BigDecimal("1000")).build(),
                boardFactory,
                fixedDice(new DiceRoll(1, 1)),
                null,
                false
        );

        Player ana = match.getPlayers().get(0);
        ana.addProperty(comp1);
        ana.addProperty(comp2);

        engine.endTurn(match.getId());
        engine.rollAndMove(match.getId());

        Player bruno = match.getPlayers().get(1);
        assertEquals(new BigDecimal("960"), bruno.getBalance());
    }

    @Test
    void shouldApplySpecialSpacesTaxPrisonRestAndLuck() {
        LuckCardDeck deck = new LuckCardDeck(List.of(
                new LuckCard("Bonus", (ctx, p) -> ctx.rewardPlayer(p, new BigDecimal("50"), GameEventType.LUCK_CARD_DRAWN, "Bonus"))
        ));
        BoardFactory boardFactory = () -> new Board(List.of(
                new StartSpace(0, "Inicio"),
                new TaxSpace(1, "Imposto", new BigDecimal("100")),
                new LuckOrSetbackSpace(2, "Sorte"),
                new RestSpace(3, "Descanso"),
                new PrisonSpace(4, "Prisao")
        ));
        GameMatch match = engine.createMatch(
                twoPlayers(),
                GameConfig.builder().initialBalance(new BigDecimal("500")).bailAmount(new BigDecimal("100")).build(),
                boardFactory,
                fixedDice(new DiceRoll(1, 0), new DiceRoll(1, 2), new DiceRoll(1, 0)),
                deck,
                false
        );

        engine.rollAndMove(match.getId());
        assertEquals(new BigDecimal("400"), match.getPlayers().get(0).getBalance());
        engine.endTurn(match.getId());

        engine.rollAndMove(match.getId());
        assertEquals(new BigDecimal("500"), match.getPlayers().get(1).getBalance());
        engine.endTurn(match.getId());

        engine.rollAndMove(match.getId());
        assertEquals(new BigDecimal("450"), match.getPlayers().get(0).getBalance());
    }

    @Test
    void shouldSendToPrisonAndReleaseOnBail() {
        BoardFactory boardFactory = () -> new Board(List.of(
                new StartSpace(0, "Inicio"),
                new PrisonSpace(1, "Prisao"),
                new RestSpace(2, "Descanso")
        ));
        GameMatch match = engine.createMatch(
                twoPlayers(),
                GameConfig.builder().initialBalance(new BigDecimal("500")).bailAmount(new BigDecimal("100")).build(),
                boardFactory,
                fixedDice(new DiceRoll(1, 0), new DiceRoll(1, 1)),
                null,
                false
        );

        engine.rollAndMove(match.getId());
        Player ana = match.getPlayers().get(0);
        assertInstanceOf(InPrisonState.class, ana.getState());

        engine.endTurn(match.getId());
        engine.rollAndMove(match.getId());
        engine.endTurn(match.getId());

        CommandResult bailResult = engine.payBail(match.getId());
        assertTrue(bailResult.success());
        assertInstanceOf(ActiveState.class, ana.getState());
        assertEquals(new BigDecimal("400"), ana.getBalance());
    }

    @Test
    void shouldExecuteTradeWhenAcceptedAndRejectWhenNotAccepted() {
        Property propA = new Property("Casa A", PropertyType.TERRENO, new BigDecimal("100"), new BigDecimal("20"), new BigDecimal("50"), 2, true, new UpgradedRentStrategy());
        Property propB = new Property("Casa B", PropertyType.BAIRRO, new BigDecimal("150"), new BigDecimal("30"), new BigDecimal("60"), 2, true, new UpgradedRentStrategy());
        BoardFactory boardFactory = () -> new Board(List.of(
                new StartSpace(0, "Inicio"),
                new PropertySpace(1, propA),
                new PropertySpace(2, propB)
        ));
        GameMatch match = engine.createMatch(
                twoPlayers(),
                GameConfig.builder().initialBalance(new BigDecimal("500")).build(),
                boardFactory,
                fixedDice(new DiceRoll(1, 1)),
                null,
                false
        );

        Player ana = match.getPlayers().get(0);
        Player bruno = match.getPlayers().get(1);
        ana.addProperty(propA);
        bruno.addProperty(propB);

        CommandResult rejected = engine.executeTrade(
                match.getId(), ana.getId(), bruno.getId(),
                List.of(propA.getId()), List.of(propB.getId()),
                new BigDecimal("50"), BigDecimal.ZERO, false
        );
        assertFalse(rejected.success());

        CommandResult accepted = engine.executeTrade(
                match.getId(), ana.getId(), bruno.getId(),
                List.of(propA.getId()), List.of(propB.getId()),
                new BigDecimal("50"), BigDecimal.ZERO, true
        );
        assertTrue(accepted.success());
        assertEquals(bruno, propA.getOwner());
        assertEquals(ana, propB.getOwner());
        assertEquals(new BigDecimal("450"), ana.getBalance());
        assertEquals(new BigDecimal("550"), bruno.getBalance());
    }

    @Test
    void shouldDeclareBankruptcyAndEndMatchWithWinnerSummary() {
        BoardFactory boardFactory = () -> new Board(List.of(
                new StartSpace(0, "Inicio"),
                new TaxSpace(1, "Imposto Pesado", new BigDecimal("500")),
                new RestSpace(2, "Descanso")
        ));
        GameMatch match = engine.createMatch(
                twoPlayers(),
                GameConfig.builder().initialBalance(new BigDecimal("100")).build(),
                boardFactory,
                fixedDice(new DiceRoll(1, 0)),
                null,
                false
        );

        engine.rollAndMove(match.getId());

        Player ana = match.getPlayers().get(0);
        Player bruno = match.getPlayers().get(1);
        assertInstanceOf(BankruptState.class, ana.getState());
        assertTrue(match.isFinished());
        assertEquals(bruno, match.getWinner());

        MatchSummary summary = engine.getSummary(match.getId());
        assertTrue(summary.finished());
        assertEquals("Bruno", summary.winnerName());
        assertEquals(2, summary.ranking().size());
        assertEquals("Bruno", summary.ranking().get(0).name());
    }

    @Test
    void shouldEndMatchWhenMaxRoundsStrategyIsReached() {
        BoardFactory boardFactory = () -> new Board(List.of(
                new StartSpace(0, "Inicio"),
                new RestSpace(1, "Descanso"),
                new RestSpace(2, "Descanso 2")
        ));
        GameConfig config = GameConfig.builder()
                .initialBalance(new BigDecimal("1000"))
                .maxRounds(1)
                .victoryStrategy(new MaxRoundsWealthStrategy())
                .build();
        GameMatch match = engine.createMatch(
                twoPlayers(),
                config,
                boardFactory,
                fixedDice(new DiceRoll(1, 0), new DiceRoll(1, 0)),
                null,
                false
        );

        engine.rollAndMove(match.getId());
        engine.endTurn(match.getId());
        engine.rollAndMove(match.getId());
        engine.endTurn(match.getId());

        assertTrue(match.isFinished());
        assertNull(match.getPendingPurchaseProperty());
    }

    @Test
    void shouldRejectPropertyPurchaseWhenInsufficientFunds() {
        Property expensive = new Property(
                "Hotel Luxo",
                PropertyType.ESTABELECIMENTO_COMERCIAL,
                new BigDecimal("500"),
                new BigDecimal("100"),
                new BigDecimal("200"),
                3,
                true,
                new UpgradedRentStrategy()
        );
        BoardFactory boardFactory = () -> new Board(List.of(
                new StartSpace(0, "Inicio"),
                new PropertySpace(1, expensive)
        ));
        GameMatch match = engine.createMatch(
                twoPlayers(),
                GameConfig.builder().initialBalance(new BigDecimal("100")).build(),
                boardFactory,
                fixedDice(new DiceRoll(1, 0)),
                null,
                false
        );

        engine.rollAndMove(match.getId());
        CommandResult result = engine.buyPendingProperty(match.getId());

        assertFalse(result.success());
        assertNull(expensive.getOwner());
    }

    @Test
    void shouldSellPropertyToBankAndLiquidateToAvoidBankruptcy() {
        Property terreno = new Property(
                "Terreno Sol",
                PropertyType.TERRENO,
                new BigDecimal("400"),
                new BigDecimal("40"),
                new BigDecimal("100"),
                3,
                true,
                new UpgradedRentStrategy()
        );
        BoardFactory boardFactory = () -> new Board(List.of(
                new StartSpace(0, "Inicio"),
                new TaxSpace(1, "Imposto Alto", new BigDecimal("250")),
                new PropertySpace(2, terreno)
        ));
        GameMatch match = engine.createMatch(
                twoPlayers(),
                GameConfig.builder().initialBalance(new BigDecimal("100")).build(),
                boardFactory,
                fixedDice(new DiceRoll(1, 0)),
                null,
                false
        );

        Player ana = match.getPlayers().get(0);
        ana.addProperty(terreno);

        engine.rollAndMove(match.getId());

        assertFalse(ana.isBankrupt());
        assertNull(terreno.getOwner());
        assertEquals(new BigDecimal("50.00"), ana.getBalance());
    }

    @Test
    void shouldSellPropertyManuallyToBank() {
        Property bairro = new Property(
                "Bairro Sul",
                PropertyType.BAIRRO,
                new BigDecimal("300"),
                new BigDecimal("45"),
                new BigDecimal("100"),
                3,
                true,
                new UpgradedRentStrategy()
        );
        BoardFactory boardFactory = () -> new Board(List.of(
                new StartSpace(0, "Inicio"),
                new PropertySpace(1, bairro)
        ));
        GameMatch match = engine.createMatch(
                twoPlayers(),
                GameConfig.builder().initialBalance(new BigDecimal("100")).build(),
                boardFactory,
                fixedDice(new DiceRoll(1, 0)),
                null,
                false
        );

        Player ana = match.getPlayers().get(0);
        ana.addProperty(bairro);

        CommandResult sellResult = engine.sellPropertyToBank(match.getId(), bairro.getId());

        assertTrue(sellResult.success());
        assertNull(bairro.getOwner());
        assertEquals(new BigDecimal("250.00"), ana.getBalance());
    }

    @Test
    void shouldSkipTurnsInPrisonAndReleaseAfterMaxPrisonTurns() {
        BoardFactory boardFactory = () -> new Board(List.of(
                new StartSpace(0, "Inicio"),
                new PrisonSpace(1, "Prisao"),
                new RestSpace(2, "Descanso")
        ));
        GameMatch match = engine.createMatch(
                twoPlayers(),
                GameConfig.builder().initialBalance(new BigDecimal("500")).maxPrisonTurns(2).build(),
                boardFactory,
                fixedDice(new DiceRoll(1, 0), new DiceRoll(1, 1), new DiceRoll(1, 1)),
                null,
                false
        );

        Player ana = match.getPlayers().get(0);
        engine.rollAndMove(match.getId());
        assertInstanceOf(InPrisonState.class, ana.getState());
        engine.endTurn(match.getId());

        engine.rollAndMove(match.getId());
        engine.endTurn(match.getId());

        engine.rollAndMove(match.getId());
        assertInstanceOf(InPrisonState.class, ana.getState());
        assertEquals(1, ana.getPrisonTurns());
        engine.endTurn(match.getId());

        engine.rollAndMove(match.getId());
        engine.endTurn(match.getId());

        engine.rollAndMove(match.getId());
        assertInstanceOf(ActiveState.class, ana.getState());
        assertEquals(0, ana.getPrisonTurns());
    }

    private List<GameEngine.PlayerInput> twoPlayers() {
        return List.of(
                new GameEngine.PlayerInput("Ana", "Cartola"),
                new GameEngine.PlayerInput("Bruno", "Carro")
        );
    }

    private Dice fixedDice(DiceRoll... rolls) {
        Queue<DiceRoll> queue = new ArrayDeque<>(List.of(rolls));
        return () -> queue.size() > 1 ? queue.poll() : queue.peek();
    }
}
