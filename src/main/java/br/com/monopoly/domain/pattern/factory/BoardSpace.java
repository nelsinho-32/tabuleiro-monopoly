package br.com.monopoly.domain.pattern.factory;

import br.com.monopoly.domain.model.GameContext;
import br.com.monopoly.domain.model.GameEventType;
import br.com.monopoly.domain.model.Player;

public abstract class BoardSpace {

    private final int index;
    private final String name;
    private final String spaceType;

    protected BoardSpace(int index, String name, String spaceType) {
        this.index = index;
        this.name = name;
        this.spaceType = spaceType;
    }

    public final void onLand(GameContext context, Player player) {
        context.publishEvent(
                GameEventType.PLAYER_MOVED,
                player.getName() + " parou na casa [" + index + "] " + name + " (" + spaceType + ").",
                player.getId()
        );
        applyEffect(context, player);
    }

    protected abstract void applyEffect(GameContext context, Player player);

    public int getIndex() {
        return index;
    }

    public String getName() {
        return name;
    }

    public String getSpaceType() {
        return spaceType;
    }
}
