package br.com.monopoly.domain.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LuckCardDeck {

    private final List<LuckCard> cards;
    private int index;

    public LuckCardDeck(List<LuckCard> cards) {
        this.cards = new ArrayList<>(cards);
        this.index = 0;
    }

    public static LuckCardDeck createDefault() {
        List<LuckCard> defaultCards = new ArrayList<>(List.of(
                new LuckCard(
                        "Restituicao do Imposto de Renda: receba R$ 150.",
                        (ctx, p) -> ctx.rewardPlayer(p, new BigDecimal("150"), GameEventType.LUCK_CARD_DRAWN, "Restituicao de IR")
                ),
                new LuckCard(
                        "Multa de transito: pague R$ 100 ao banco.",
                        (ctx, p) -> ctx.chargePlayer(p, null, new BigDecimal("100"), "Multa de transito")
                ),
                new LuckCard(
                        "Dividendos empresariais: receba R$ 200.",
                        (ctx, p) -> ctx.rewardPlayer(p, new BigDecimal("200"), GameEventType.LUCK_CARD_DRAWN, "Dividendos empresariais")
                ),
                new LuckCard(
                        "Reforma emergencial: pague R$ 150 ao banco.",
                        (ctx, p) -> ctx.chargePlayer(p, null, new BigDecimal("150"), "Reforma emergencial")
                ),
                new LuckCard(
                        "Premio na loteria local: receba R$ 250.",
                        (ctx, p) -> ctx.rewardPlayer(p, new BigDecimal("250"), GameEventType.LUCK_CARD_DRAWN, "Premio na loteria")
                ),
                new LuckCard(
                        "Ordem judicial: va direto para a Prisao.",
                        (ctx, p) -> ctx.sendPlayerToPrison(p, "Ordem judicial de Sorte ou Reves")
                )
        ));
        Collections.shuffle(defaultCards);
        return new LuckCardDeck(defaultCards);
    }

    public LuckCard draw() {
        if (cards.isEmpty()) {
            throw new IllegalStateException("Baralho de Sorte ou Reves vazio.");
        }
        LuckCard card = cards.get(index);
        index = (index + 1) % cards.size();
        return card;
    }
}
