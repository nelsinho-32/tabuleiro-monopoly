package br.com.monopoly.domain.pattern.command;

import br.com.monopoly.domain.model.GameContext;
import br.com.monopoly.domain.model.GameEventType;
import br.com.monopoly.domain.model.GameMatch;
import br.com.monopoly.domain.model.Player;
import br.com.monopoly.domain.model.Property;

import java.math.BigDecimal;

public class SellPropertyToBankCommand implements GameCommand {

    private final GameContext context;
    private final String propertyId;

    public SellPropertyToBankCommand(GameContext context, String propertyId) {
        this.context = context;
        this.propertyId = propertyId;
    }

    @Override
    public CommandResult execute() {
        GameMatch match = context.getMatch();
        if (match.isFinished()) {
            return new CommandResult(false, "Partida ja encerrada.", match);
        }

        Player player = match.getCurrentPlayer();
        Property property = match.getBoard().findPropertyById(propertyId).orElse(null);
        if (property == null || !player.equals(property.getOwner())) {
            return new CommandResult(false, "Propriedade nao pertence ao jogador atual.", match);
        }

        BigDecimal liquidationValue = property.getLiquidationValue();
        player.removeProperty(property);
        property.resetForBank();
        player.credit(liquidationValue);

        context.publishEvent(
                GameEventType.PROPERTY_SOLD,
                player.getName() + " vendeu " + property.getName() + " ao banco por R$ " + liquidationValue,
                player.getId()
        );
        return new CommandResult(true, "Propriedade vendida ao banco.", match);
    }
}
