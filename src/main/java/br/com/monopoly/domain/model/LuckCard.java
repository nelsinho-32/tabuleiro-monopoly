package br.com.monopoly.domain.model;

import java.util.function.BiConsumer;

public class LuckCard {

    private final String description;
    private final BiConsumer<GameContext, Player> effect;

    public LuckCard(String description, BiConsumer<GameContext, Player> effect) {
        this.description = description;
        this.effect = effect;
    }

    public void apply(GameContext context, Player player) {
        context.publishEvent(
                GameEventType.LUCK_CARD_DRAWN,
                player.getName() + " tirou carta: " + description,
                player.getId()
        );
        effect.accept(context, player);
    }

    public String getDescription() {
        return description;
    }
}
