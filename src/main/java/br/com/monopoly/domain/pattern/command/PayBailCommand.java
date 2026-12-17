package br.com.monopoly.domain.pattern.command;

import br.com.monopoly.domain.model.GameContext;
import br.com.monopoly.domain.model.GameEventType;
import br.com.monopoly.domain.model.GameMatch;
import br.com.monopoly.domain.model.Player;
import br.com.monopoly.domain.pattern.state.ActiveState;
import br.com.monopoly.domain.pattern.state.InPrisonState;

import java.math.BigDecimal;

public class PayBailCommand implements GameCommand {

    private final GameContext context;

    public PayBailCommand(GameContext context) {
        this.context = context;
    }

    @Override
    public CommandResult execute() {
        GameMatch match = context.getMatch();
        if (match.isFinished()) {
            return new CommandResult(false, "Partida ja encerrada.", match);
        }

        Player player = match.getCurrentPlayer();
        if (!(player.getState() instanceof InPrisonState)) {
            return new CommandResult(false, "Jogador nao esta preso.", match);
        }
        if (match.isRolledThisTurn()) {
            return new CommandResult(false, "Turno ja utilizado. Pague a fianca no proximo turno.", match);
        }

        BigDecimal bail = match.getConfig().getBailAmount();
        if (!player.canAfford(bail)) {
            return new CommandResult(false, "Saldo insuficiente para pagar fianca.", match);
        }

        player.debit(bail);
        player.resetPrisonTurns();
        player.setState(new ActiveState());

        context.publishEvent(
                GameEventType.BAIL_PAID,
                player.getName() + " pagou fianca de R$ " + bail + " e saiu da prisao.",
                player.getId()
        );
        return new CommandResult(true, "Fianca paga. Jogador livre para lancar os dados.", match);
    }
}
