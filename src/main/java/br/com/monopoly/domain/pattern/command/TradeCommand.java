package br.com.monopoly.domain.pattern.command;

import br.com.monopoly.domain.model.GameContext;
import br.com.monopoly.domain.model.GameEventType;
import br.com.monopoly.domain.model.GameMatch;
import br.com.monopoly.domain.model.Player;
import br.com.monopoly.domain.model.Property;
import br.com.monopoly.domain.model.TradeOffer;

import java.math.BigDecimal;

public class TradeCommand implements GameCommand {

    private final GameContext context;
    private final TradeOffer offer;

    public TradeCommand(GameContext context, TradeOffer offer) {
        this.context = context;
        this.offer = offer;
    }

    @Override
    public CommandResult execute() {
        GameMatch match = context.getMatch();
        if (match.isFinished()) {
            return new CommandResult(false, "Partida ja encerrada.", match);
        }
        if (!offer.isAcceptedByRecipient()) {
            return new CommandResult(false, "Negociacao requer aceite de ambos os jogadores.", match);
        }

        Player proposer = offer.getProposer();
        Player recipient = offer.getRecipient();
        if (proposer == null || recipient == null || proposer.equals(recipient)) {
            return new CommandResult(false, "Jogadores invalidos para negociacao.", match);
        }
        if (proposer.isBankrupt() || recipient.isBankrupt()) {
            return new CommandResult(false, "Jogadores falidos nao podem negociar.", match);
        }

        BigDecimal offeredCash = offer.getOfferedCash();
        BigDecimal requestedCash = offer.getRequestedCash();
        if (offeredCash.compareTo(BigDecimal.ZERO) < 0 || requestedCash.compareTo(BigDecimal.ZERO) < 0) {
            return new CommandResult(false, "Valores monetarios nao podem ser negativos.", match);
        }
        boolean hasItems = !offer.getOfferedProperties().isEmpty()
                || !offer.getRequestedProperties().isEmpty()
                || offeredCash.compareTo(BigDecimal.ZERO) > 0
                || requestedCash.compareTo(BigDecimal.ZERO) > 0;
        if (!hasItems) {
            return new CommandResult(false, "Negociacao deve envolver propriedades ou valores.", match);
        }
        if (!proposer.canAfford(offeredCash) || !recipient.canAfford(requestedCash)) {
            return new CommandResult(false, "Saldo insuficiente para concluir a negociacao.", match);
        }

        for (Property p : offer.getOfferedProperties()) {
            if (!proposer.equals(p.getOwner())) {
                return new CommandResult(false, "Propriedade ofertada nao pertence ao proponente: " + p.getName(), match);
            }
        }
        for (Property p : offer.getRequestedProperties()) {
            if (!recipient.equals(p.getOwner())) {
                return new CommandResult(false, "Propriedade solicitada nao pertence ao destinatario: " + p.getName(), match);
            }
        }

        if (offeredCash.compareTo(BigDecimal.ZERO) > 0) {
            proposer.debit(offeredCash);
            recipient.credit(offeredCash);
        }
        if (requestedCash.compareTo(BigDecimal.ZERO) > 0) {
            recipient.debit(requestedCash);
            proposer.credit(requestedCash);
        }

        for (Property p : offer.getOfferedProperties()) {
            proposer.removeProperty(p);
            recipient.addProperty(p);
        }
        for (Property p : offer.getRequestedProperties()) {
            recipient.removeProperty(p);
            proposer.addProperty(p);
        }

        context.publishEvent(
                GameEventType.TRADE_EXECUTED,
                "Negociacao concluida entre " + proposer.getName() + " e " + recipient.getName() + ".",
                proposer.getId()
        );
        return new CommandResult(true, "Negociacao realizada com sucesso.", match);
    }
}
