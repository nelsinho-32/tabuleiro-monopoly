package br.com.monopoly.domain.pattern.state;

import br.com.monopoly.domain.model.GameEvent;
import br.com.monopoly.domain.model.GameEventType;
import br.com.monopoly.domain.model.GameMatch;
import br.com.monopoly.domain.model.Player;
import br.com.monopoly.domain.pattern.observer.GameEventPublisher;

public class InPrisonState implements PlayerState {

    @Override
    public String getName() {
        return "PRESO";
    }

    @Override
    public boolean canRollAndMove() {
        return false;
    }

    @Override
    public boolean isSolvent() {
        return true;
    }

    @Override
    public void handleBlockedTurn(GameMatch match, Player player, GameEventPublisher publisher) {
        player.incrementPrisonTurns();
        if (player.getPrisonTurns() >= match.getConfig().getMaxPrisonTurns()) {
            player.resetPrisonTurns();
            player.setState(new ActiveState());
            publisher.publish(GameEvent.of(
                    GameEventType.PRISON_TURN_SKIPPED,
                    player.getName() + " cumpriu a pena e esta livre para o proximo turno.",
                    player.getId()
            ));
            return;
        }
        publisher.publish(GameEvent.of(
                GameEventType.PRISON_TURN_SKIPPED,
                player.getName() + " esta na prisao e perdeu a vez ("
                        + player.getPrisonTurns() + "/" + match.getConfig().getMaxPrisonTurns() + ").",
                player.getId()
        ));
    }
}
