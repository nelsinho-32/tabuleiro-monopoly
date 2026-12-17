package br.com.monopoly.domain.pattern.factory;

import br.com.monopoly.domain.model.GameContext;
import br.com.monopoly.domain.model.Player;

public class PrisonSpace extends BoardSpace {

    public PrisonSpace(int index, String name) {
        super(index, name, "PRISAO");
    }

    @Override
    protected void applyEffect(GameContext context, Player player) {
        context.sendPlayerToPrison(player, "Parou na casa de Prisao");
    }
}
