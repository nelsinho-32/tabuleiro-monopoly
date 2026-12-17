package br.com.monopoly.domain.pattern.factory;

import br.com.monopoly.domain.model.GameContext;
import br.com.monopoly.domain.model.LuckCard;
import br.com.monopoly.domain.model.Player;

public class LuckOrSetbackSpace extends BoardSpace {

    public LuckOrSetbackSpace(int index, String name) {
        super(index, name, "SORTE_OU_REVES");
    }

    @Override
    protected void applyEffect(GameContext context, Player player) {
        LuckCard card = context.drawLuckCard();
        card.apply(context, player);
    }
}
