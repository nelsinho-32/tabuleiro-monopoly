package br.com.monopoly.domain.model;

import java.math.BigDecimal;

public interface GameContext {
    GameMatch getMatch();

    DiceRoll getLastRoll();

    void publishEvent(GameEventType type, String message, String playerId);

    void chargePlayer(Player debtor, Player creditor, BigDecimal amount, String reason);

    void rewardPlayer(Player player, BigDecimal amount, GameEventType eventType, String reason);

    void sendPlayerToPrison(Player player, String reason);

    LuckCard drawLuckCard();

    void markPropertyAvailableForPurchase(Property property);
}
