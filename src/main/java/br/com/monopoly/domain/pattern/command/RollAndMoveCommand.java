package br.com.monopoly.domain.pattern.command;

import br.com.monopoly.domain.model.Board;
import br.com.monopoly.domain.model.DiceRoll;
import br.com.monopoly.domain.model.GameContext;
import br.com.monopoly.domain.model.GameEventType;
import br.com.monopoly.domain.model.GameMatch;
import br.com.monopoly.domain.model.Player;
import br.com.monopoly.domain.pattern.factory.BoardSpace;

public class RollAndMoveCommand implements GameCommand {

    private final GameContext context;

    public RollAndMoveCommand(GameContext context) {
        this.context = context;
    }

    @Override
    public CommandResult execute() {
        GameMatch match = context.getMatch();
        if (match.isFinished()) {
            return new CommandResult(false, "Partida ja encerrada.", match);
        }

        Player player = match.getCurrentPlayer();
        if (!player.getState().canRollAndMove()) {
            player.getState().handleBlockedTurn(match, player, match.getEventPublisher());
            match.setRolledThisTurn(true);
            return new CommandResult(true, "Jogador bloqueado neste turno (" + player.getState().getName() + ").", match);
        }

        if (match.isRolledThisTurn()) {
            return new CommandResult(false, "Dados ja foram lancados neste turno.", match);
        }

        DiceRoll roll = match.getDice().roll();
        match.setLastRoll(roll);
        match.setRolledThisTurn(true);

        context.publishEvent(
                GameEventType.DICE_ROLLED,
                player.getName() + " lancou os dados: " + roll.die1() + " + " + roll.die2() + " = " + roll.total(),
                player.getId()
        );

        Board.MovementResult movement = match.getBoard().calculateMovement(player.getPosition(), roll.total());
        player.setPosition(movement.newPosition());

        if (movement.completedLap()) {
            context.rewardPlayer(
                    player,
                    match.getConfig().getLapReward(),
                    GameEventType.LAP_COMPLETED,
                    "Completou uma volta no tabuleiro"
            );
        }

        BoardSpace landedSpace = match.getBoard().getSpace(movement.newPosition());
        landedSpace.onLand(context, player);

        return new CommandResult(true, "Jogada realizada com sucesso.", match);
    }
}
