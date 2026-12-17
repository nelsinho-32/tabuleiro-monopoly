package br.com.monopoly.domain.pattern.state;

import br.com.monopoly.domain.model.GameMatch;
import br.com.monopoly.domain.model.Player;
import br.com.monopoly.domain.pattern.observer.GameEventPublisher;

public interface PlayerState {
    String getName();

    boolean canRollAndMove();

    boolean isSolvent();

    void handleBlockedTurn(GameMatch match, Player player, GameEventPublisher publisher);
}
