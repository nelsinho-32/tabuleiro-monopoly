package br.com.monopoly.domain.pattern.command;

import br.com.monopoly.domain.model.GameContext;
import br.com.monopoly.domain.model.GameEventType;
import br.com.monopoly.domain.model.GameMatch;
import br.com.monopoly.domain.model.Player;
import br.com.monopoly.domain.model.Property;

public class UpgradePropertyCommand implements GameCommand {

    private final GameContext context;
    private final String propertyId;

    public UpgradePropertyCommand(GameContext context, String propertyId) {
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
        if (!property.canUpgrade()) {
            return new CommandResult(false, "Propriedade nao pode receber melhorias.", match);
        }
        if (!player.canAfford(property.getUpgradeCost())) {
            return new CommandResult(false, "Saldo insuficiente para melhorar " + property.getName(), match);
        }

        player.debit(property.getUpgradeCost());
        property.upgrade();

        context.publishEvent(
                GameEventType.PROPERTY_UPGRADED,
                player.getName() + " melhorou " + property.getName() + " para o nivel " + property.getUpgradeLevel(),
                player.getId()
        );
        return new CommandResult(true, "Melhoria realizada com sucesso.", match);
    }
}
