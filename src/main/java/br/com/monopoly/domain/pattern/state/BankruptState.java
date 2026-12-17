package br.com.monopoly.domain.pattern.state;

import br.com.monopoly.domain.model.GameMatch;
import br.com.monopoly.domain.model.Player;
import br.com.monopoly.domain.pattern.observer.GameEventPublisher;

public class BankruptState implements PlayerState {

    @Override
    public String getName() {
        return "FALIDO";
    }

    @Override
    public boolean canRollAndMove() {
        return false;
    }

    @Override
    public boolean isSolvent() {
        return false;
    }

    @Override
    public void handleBlockedTurn(GameMatch match, Player player, GameEventPublisher publisher) {
    }
}
