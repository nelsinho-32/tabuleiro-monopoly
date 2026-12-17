package br.com.monopoly.domain.pattern.command;

import br.com.monopoly.domain.model.GameContext;
import br.com.monopoly.domain.model.GameEventType;
import br.com.monopoly.domain.model.GameMatch;
import br.com.monopoly.domain.model.Player;
import br.com.monopoly.domain.model.Property;

public class BuyPropertyCommand implements GameCommand {

    private final GameContext context;

    public BuyPropertyCommand(GameContext context) {
        this.context = context;
    }

    @Override
    public CommandResult execute() {
        GameMatch match = context.getMatch();
        if (match.isFinished()) {
            return new CommandResult(false, "Partida ja encerrada.", match);
        }

        Player player = match.getCurrentPlayer();
        Property property = match.getPendingPurchaseProperty();
        if (property == null) {
            return new CommandResult(false, "Nenhuma propriedade disponivel para compra neste turno.", match);
        }
        if (property.getOwner() != null || !property.isPurchasable()) {
            return new CommandResult(false, "Propriedade indisponivel para aquisicao.", match);
        }
        if (!player.canAfford(property.getPurchasePrice())) {
            return new CommandResult(false, "Saldo insuficiente para comprar " + property.getName() + ".", match);
        }

        player.debit(property.getPurchasePrice());
        player.addProperty(property);
        match.setPendingPurchaseProperty(null);

        context.publishEvent(
                GameEventType.PROPERTY_BOUGHT,
                player.getName() + " comprou " + property.getName() + " por R$ " + property.getPurchasePrice(),
                player.getId()
        );
        return new CommandResult(true, "Propriedade adquirida com sucesso.", match);
    }
}
