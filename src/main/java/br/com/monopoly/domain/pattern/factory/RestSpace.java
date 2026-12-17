package br.com.monopoly.domain.pattern.factory;

import br.com.monopoly.domain.model.GameContext;
import br.com.monopoly.domain.model.Player;

public class RestSpace extends BoardSpace {

    public RestSpace(int index, String name) {
        super(index, name, "DESCANSO");
    }

    @Override
    protected void applyEffect(GameContext context, Player player) {
    }
}
