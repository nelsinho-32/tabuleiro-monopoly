package br.com.monopoly.domain.pattern.strategy;

import br.com.monopoly.domain.model.GameMatch;
import br.com.monopoly.domain.model.Player;

import java.util.Comparator;
import java.util.List;

public class MaxRoundsWealthStrategy implements VictoryConditionStrategy {

    @Override
    public boolean isGameOver(GameMatch match) {
        long solventCount = match.getSolventPlayers().size();
        return solventCount <= 1 || match.getRound() > match.getConfig().getMaxRounds();
    }

    @Override
    public Player determineWinner(GameMatch match) {
        List<Player> solvent = match.getSolventPlayers();
        if (solvent.size() == 1) {
            return solvent.get(0);
        }
        return solvent.stream()
                .max(Comparator.comparing(Player::calculateNetWorth))
                .orElse(null);
    }
}
