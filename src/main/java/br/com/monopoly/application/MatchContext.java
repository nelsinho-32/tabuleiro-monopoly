package br.com.monopoly.application;

import br.com.monopoly.domain.model.DiceRoll;
import br.com.monopoly.domain.model.GameContext;
import br.com.monopoly.domain.model.GameEvent;
import br.com.monopoly.domain.model.GameEventType;
import br.com.monopoly.domain.model.GameMatch;
import br.com.monopoly.domain.model.LuckCard;
import br.com.monopoly.domain.model.Player;
import br.com.monopoly.domain.model.Property;
import br.com.monopoly.domain.pattern.state.InPrisonState;
import br.com.monopoly.domain.pattern.strategy.VictoryConditionStrategy;

import java.math.BigDecimal;
import java.util.ArrayList;

public class MatchContext implements GameContext {

    private final GameMatch match;

    public MatchContext(GameMatch match) {
        this.match = match;
    }

    @Override
    public GameMatch getMatch() {
        return match;
    }

    @Override
    public DiceRoll getLastRoll() {
        return match.getLastRoll();
    }

    @Override
    public void publishEvent(GameEventType type, String message, String playerId) {
        match.getEventPublisher().publish(GameEvent.of(type, message, playerId));
    }

    @Override
    public void chargePlayer(Player debtor, Player creditor, BigDecimal amount, String reason) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0 || debtor.isBankrupt()) {
            return;
        }

        if (!debtor.canAfford(amount)) {
            liquidateAssetsIfPossible(debtor, amount);
        }

        if (debtor.canAfford(amount)) {
            debtor.debit(amount);
            if (creditor != null) {
                creditor.credit(amount);
                publishEvent(
                        GameEventType.RENT_PAID,
                        debtor.getName() + " pagou R$ " + amount + " para " + creditor.getName() + " (" + reason + ").",
                        debtor.getId()
                );
            } else {
                publishEvent(
                        GameEventType.TAX_PAID,
                        debtor.getName() + " pagou R$ " + amount + " ao banco (" + reason + ").",
                        debtor.getId()
                );
            }
            return;
        }

        BigDecimal remainingCash = debtor.getBalance();
        if (creditor != null && remainingCash.compareTo(BigDecimal.ZERO) > 0) {
            creditor.credit(remainingCash);
        }

        debtor.declareBankruptcy();
        publishEvent(
                GameEventType.PLAYER_BANKRUPT,
                debtor.getName() + " faliu ao nao conseguir pagar R$ " + amount + " (" + reason + ").",
                debtor.getId()
        );

        VictoryConditionStrategy strategy = match.getConfig().getVictoryStrategy();
        if (strategy.isGameOver(match)) {
            match.finishMatch(strategy.determineWinner(match));
        }
    }

    private void liquidateAssetsIfPossible(Player debtor, BigDecimal targetAmount) {
        BigDecimal maxPossible = debtor.getBalance().add(debtor.getTotalLiquidationValue());
        if (maxPossible.compareTo(targetAmount) < 0) {
            return;
        }
        for (Property property : new ArrayList<>(debtor.getProperties())) {
            if (debtor.canAfford(targetAmount)) {
                break;
            }
            BigDecimal value = property.getLiquidationValue();
            debtor.removeProperty(property);
            property.resetForBank();
            debtor.credit(value);
            publishEvent(
                    GameEventType.PROPERTY_SOLD,
                    debtor.getName() + " liquidou " + property.getName() + " por R$ " + value + " para cobrir divida.",
                    debtor.getId()
            );
        }
    }

    @Override
    public void rewardPlayer(Player player, BigDecimal amount, GameEventType eventType, String reason) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0 || player.isBankrupt()) {
            return;
        }
        player.credit(amount);
        publishEvent(
                eventType,
                player.getName() + " recebeu R$ " + amount + " (" + reason + ").",
                player.getId()
        );
    }

    @Override
    public void sendPlayerToPrison(Player player, String reason) {
        if (player.isBankrupt()) {
            return;
        }
        int prisonIndex = match.getBoard().findPrisonIndex();
        player.setPosition(prisonIndex);
        player.resetPrisonTurns();
        player.setState(new InPrisonState());
        publishEvent(
                GameEventType.SENT_TO_PRISON,
                player.getName() + " foi enviado para a Prisao (" + reason + ").",
                player.getId()
        );
    }

    @Override
    public LuckCard drawLuckCard() {
        return match.getDeck().draw();
    }

    @Override
    public void markPropertyAvailableForPurchase(Property property) {
        match.setPendingPurchaseProperty(property);
    }
}
