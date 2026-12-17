package br.com.monopoly.domain.pattern.factory;

import br.com.monopoly.domain.model.GameContext;
import br.com.monopoly.domain.model.Player;

public class StartSpace extends BoardSpace {

    public StartSpace(int index, String name) {
        super(index, name, "INICIO");
    }

    @Override
    protected void applyEffect(GameContext context, Player player) {
    }
}
