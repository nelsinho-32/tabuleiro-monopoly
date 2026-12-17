package br.com.monopoly.domain.model;

import br.com.monopoly.domain.pattern.observer.GameEventPublisher;
import br.com.monopoly.domain.pattern.observer.InMemoryEventHistoryListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class GameMatch {

    private final String id;
    private final Board board;
    private final List<Player> players;
    private final LuckCardDeck deck;
    private final GameConfig config;
    private final Dice dice;
    private final GameEventPublisher eventPublisher;
    private final InMemoryEventHistoryListener eventHistory;

    private int currentPlayerIndex;
    private int round;
    private boolean finished;
    private Player winner;
    private DiceRoll lastRoll;
    private Property pendingPurchaseProperty;
    private boolean rolledThisTurn;

    public GameMatch(
            Board board,
            List<Player> players,
            LuckCardDeck deck,
            GameConfig config,
            Dice dice
    ) {
        if (players == null || players.size() < 2) {
            throw new IllegalArgumentException("A partida exige no minimo 2 jogadores.");
        }
        this.id = UUID.randomUUID().toString();
        this.board = board;
        this.players = new ArrayList<>(players);
        this.deck = deck;
        this.config = config;
        this.dice = dice;
        this.eventPublisher = new GameEventPublisher();
        this.eventHistory = new InMemoryEventHistoryListener();
        this.eventPublisher.subscribe(this.eventHistory);
        this.currentPlayerIndex = 0;
        this.round = 1;
        this.finished = false;
        this.rolledThisTurn = false;
    }

    public Player getCurrentPlayer() {
        return players.get(currentPlayerIndex);
    }

    public List<Player> getSolventPlayers() {
        return players.stream()
                .filter(p -> !p.isBankrupt())
                .toList();
    }

    public Optional<Player> findPlayerById(String playerId) {
        return players.stream()
                .filter(p -> p.getId().equals(playerId))
                .findFirst();
    }

    public void advanceTurn() {
        if (finished) {
            return;
        }
        this.pendingPurchaseProperty = null;
        this.rolledThisTurn = false;

        int attempts = 0;
        do {
            currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
            if (currentPlayerIndex == 0) {
                round++;
            }
            attempts++;
        } while (getCurrentPlayer().isBankrupt() && attempts <= players.size());
    }

    public void finishMatch(Player winner) {
        this.finished = true;
        this.winner = winner;
        this.pendingPurchaseProperty = null;
        String winnerName = winner != null ? winner.getName() : "Sem vencedor";
        eventPublisher.publish(GameEvent.of(
                GameEventType.MATCH_ENDED,
                "Partida encerrada! Vencedor: " + winnerName,
                winner != null ? winner.getId() : null
        ));
    }

    public String getId() {
        return id;
    }

    public Board getBoard() {
        return board;
    }

    public List<Player> getPlayers() {
        return Collections.unmodifiableList(players);
    }

    public LuckCardDeck getDeck() {
        return deck;
    }

    public GameConfig getConfig() {
        return config;
    }

    public Dice getDice() {
        return dice;
    }

    public GameEventPublisher getEventPublisher() {
        return eventPublisher;
    }

    public List<GameEvent> getEventHistory() {
        return eventHistory.getEvents();
    }

    public int getCurrentPlayerIndex() {
        return currentPlayerIndex;
    }

    public int getRound() {
        return round;
    }

    public boolean isFinished() {
        return finished;
    }

    public Player getWinner() {
        return winner;
    }

    public DiceRoll getLastRoll() {
        return lastRoll;
    }

    public void setLastRoll(DiceRoll lastRoll) {
        this.lastRoll = lastRoll;
    }

    public Property getPendingPurchaseProperty() {
        return pendingPurchaseProperty;
    }

    public void setPendingPurchaseProperty(Property pendingPurchaseProperty) {
        this.pendingPurchaseProperty = pendingPurchaseProperty;
    }

    public boolean isRolledThisTurn() {
        return rolledThisTurn;
    }

    public void setRolledThisTurn(boolean rolledThisTurn) {
        this.rolledThisTurn = rolledThisTurn;
    }
}
