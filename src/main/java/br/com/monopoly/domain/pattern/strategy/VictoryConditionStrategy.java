package br.com.monopoly.domain.pattern.strategy;

import br.com.monopoly.domain.model.GameMatch;
import br.com.monopoly.domain.model.Player;

public interface VictoryConditionStrategy {
    boolean isGameOver(GameMatch match);

    Player determineWinner(GameMatch match);
}
