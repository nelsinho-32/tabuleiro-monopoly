package br.com.monopoly.domain.pattern.state;

import br.com.monopoly.domain.model.GameMatch;
import br.com.monopoly.domain.model.Player;
import br.com.monopoly.domain.pattern.observer.GameEventPublisher;

public class ActiveState implements PlayerState {

    @Override
    public String getName() {
        return "ATIVO";
    }

    @Override
    public boolean canRollAndMove() {
        return true;
    }

    @Override
    public boolean isSolvent() {
        return true;
    }

    @Override
    public void handleBlockedTurn(GameMatch match, Player player, GameEventPublisher publisher) {
    }
}
