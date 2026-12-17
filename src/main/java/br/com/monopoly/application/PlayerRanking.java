package br.com.monopoly.application;

import java.math.BigDecimal;

public record PlayerRanking(
        int position,
        String playerId,
        String name,
        String character,
        BigDecimal balance,
        BigDecimal netWorth,
        int propertyCount,
        String status
) {
}
