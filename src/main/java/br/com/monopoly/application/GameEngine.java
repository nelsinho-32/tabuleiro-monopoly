package br.com.monopoly.application;

import br.com.monopoly.domain.model.Board;
import br.com.monopoly.domain.model.Dice;
import br.com.monopoly.domain.model.GameConfig;
import br.com.monopoly.domain.model.GameEvent;
import br.com.monopoly.domain.model.GameEventType;
import br.com.monopoly.domain.model.GameMatch;
import br.com.monopoly.domain.model.LuckCardDeck;
import br.com.monopoly.domain.model.Player;
import br.com.monopoly.domain.model.Property;
import br.com.monopoly.domain.model.RandomDice;
import br.com.monopoly.domain.model.TradeOffer;
import br.com.monopoly.domain.pattern.command.BuyPropertyCommand;
import br.com.monopoly.domain.pattern.command.CommandResult;
import br.com.monopoly.domain.pattern.command.GameCommand;
import br.com.monopoly.domain.pattern.command.PayBailCommand;
import br.com.monopoly.domain.pattern.command.RollAndMoveCommand;
import br.com.monopoly.domain.pattern.command.SellPropertyToBankCommand;
import br.com.monopoly.domain.pattern.command.TradeCommand;
import br.com.monopoly.domain.pattern.command.UpgradePropertyCommand;
import br.com.monopoly.domain.pattern.factory.BoardFactory;
import br.com.monopoly.domain.pattern.factory.DefaultBoardFactory;
import br.com.monopoly.domain.pattern.strategy.VictoryConditionStrategy;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class GameEngine {

    private final Map<String, GameMatch> matches = new ConcurrentHashMap<>();

    public record PlayerInput(String name, String character) {
    }

    public GameMatch createMatch(
            List<PlayerInput> playerInputs,
            GameConfig config,
            BoardFactory boardFactory,
            Dice dice,
            LuckCardDeck deck,
            boolean shuffleTurnOrder
    ) {
        if (playerInputs == null || playerInputs.size() < 2) {
            throw new IllegalArgumentException("A partida deve possuir no minimo dois jogadores.");
        }

        GameConfig effectiveConfig = config != null ? config : GameConfig.builder().build();
        Board board = (boardFactory != null ? boardFactory : new DefaultBoardFactory()).createBoard();
        Dice effectiveDice = dice != null ? dice : new RandomDice();
        LuckCardDeck effectiveDeck = deck != null ? deck : LuckCardDeck.createDefault();

        List<Player> players = new ArrayList<>();
        for (PlayerInput input : playerInputs) {
            if (input.name() == null || input.name().isBlank()) {
                throw new IllegalArgumentException("Nome do jogador e obrigatorio.");
            }
            if (input.character() == null || input.character().isBlank()) {
                throw new IllegalArgumentException("Personagem do jogador e obrigatorio.");
            }
            players.add(new Player(input.name().trim(), input.character().trim(), effectiveConfig.getInitialBalance()));
        }

        if (shuffleTurnOrder) {
            Collections.shuffle(players);
        }

        GameMatch match = new GameMatch(board, players, effectiveDeck, effectiveConfig, effectiveDice);
        match.getEventPublisher().publish(GameEvent.of(
                GameEventType.MATCH_STARTED,
                "Partida iniciada com " + players.size() + " jogadores. Primeiro a jogar: " + match.getCurrentPlayer().getName(),
                match.getCurrentPlayer().getId()
        ));

        matches.put(match.getId(), match);
        return match;
    }

    public GameMatch getMatch(String matchId) {
        GameMatch match = matches.get(matchId);
        if (match == null) {
            throw new NoSuchElementException("Partida nao encontrada: " + matchId);
        }
        return match;
    }

    public CommandResult rollAndMove(String matchId) {
        GameMatch match = getMatch(matchId);
        return executeCommand(new RollAndMoveCommand(new MatchContext(match)));
    }

    public CommandResult buyPendingProperty(String matchId) {
        GameMatch match = getMatch(matchId);
        return executeCommand(new BuyPropertyCommand(new MatchContext(match)));
    }

    public CommandResult upgradeProperty(String matchId, String propertyId) {
        GameMatch match = getMatch(matchId);
        return executeCommand(new UpgradePropertyCommand(new MatchContext(match), propertyId));
    }

    public CommandResult sellPropertyToBank(String matchId, String propertyId) {
        GameMatch match = getMatch(matchId);
        return executeCommand(new SellPropertyToBankCommand(new MatchContext(match), propertyId));
    }

    public CommandResult payBail(String matchId) {
        GameMatch match = getMatch(matchId);
        return executeCommand(new PayBailCommand(new MatchContext(match)));
    }

    public CommandResult executeTrade(
            String matchId,
            String proposerId,
            String recipientId,
            List<String> offeredPropertyIds,
            List<String> requestedPropertyIds,
            BigDecimal offeredCash,
            BigDecimal requestedCash,
            boolean acceptedByRecipient
    ) {
        GameMatch match = getMatch(matchId);
        Player proposer = match.findPlayerById(proposerId)
                .orElseThrow(() -> new NoSuchElementException("Proponente nao encontrado."));
        Player recipient = match.findPlayerById(recipientId)
                .orElseThrow(() -> new NoSuchElementException("Destinatario nao encontrado."));

        List<Property> offeredProps = resolveProperties(match, offeredPropertyIds);
        List<Property> requestedProps = resolveProperties(match, requestedPropertyIds);

        TradeOffer offer = TradeOffer.builder()
                .proposer(proposer)
                .recipient(recipient)
                .offeredProperties(offeredProps)
                .requestedProperties(requestedProps)
                .offeredCash(offeredCash)
                .requestedCash(requestedCash)
                .acceptedByRecipient(acceptedByRecipient)
                .build();

        return executeCommand(new TradeCommand(new MatchContext(match), offer));
    }

    public GameMatch endTurn(String matchId) {
        GameMatch match = getMatch(matchId);
        if (match.isFinished()) {
            return match;
        }
        match.advanceTurn();
        VictoryConditionStrategy strategy = match.getConfig().getVictoryStrategy();
        if (strategy.isGameOver(match)) {
            match.finishMatch(strategy.determineWinner(match));
        }
        return match;
    }

    public MatchSummary getSummary(String matchId) {
        GameMatch match = getMatch(matchId);
        List<Player> sorted = match.getPlayers().stream()
                .sorted(Comparator
                        .comparing(Player::isBankrupt)
                        .thenComparing(Comparator.comparing(Player::calculateNetWorth).reversed()))
                .toList();

        List<PlayerRanking> rankings = new ArrayList<>();
        for (int i = 0; i < sorted.size(); i++) {
            Player p = sorted.get(i);
            rankings.add(new PlayerRanking(
                    i + 1,
                    p.getId(),
                    p.getName(),
                    p.getCharacter(),
                    p.getBalance(),
                    p.calculateNetWorth(),
                    p.getProperties().size(),
                    p.getState().getName()
            ));
        }

        Player winner = match.getWinner();
        return new MatchSummary(
                match.getId(),
                match.isFinished(),
                match.getRound(),
                winner != null ? winner.getName() : null,
                winner != null ? winner.getCharacter() : null,
                rankings
        );
    }

    private List<Property> resolveProperties(GameMatch match, List<String> propertyIds) {
        if (propertyIds == null || propertyIds.isEmpty()) {
            return List.of();
        }
        List<Property> result = new ArrayList<>();
        for (String id : propertyIds) {
            Property property = match.getBoard().findPropertyById(id)
                    .orElseThrow(() -> new NoSuchElementException("Propriedade nao encontrada: " + id));
            result.add(property);
        }
        return result;
    }

    private CommandResult executeCommand(GameCommand command) {
        CommandResult result = command.execute();
        GameMatch match = result.match();
        if (!match.isFinished()) {
            VictoryConditionStrategy strategy = match.getConfig().getVictoryStrategy();
            if (strategy.isGameOver(match)) {
                match.finishMatch(strategy.determineWinner(match));
            }
        }
        return result;
    }
}
