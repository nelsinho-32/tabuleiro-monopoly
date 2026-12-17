package br.com.monopoly.presentation.rest.dto;

import java.math.BigDecimal;
import java.util.List;

public record CreateGameRequest(
        List<PlayerSetupRequest> players,
        BigDecimal initialBalance,
        BigDecimal lapReward,
        Integer maxRounds,
        Boolean useMaxRoundsVictory,
        Boolean shuffleOrder
) {
    public record PlayerSetupRequest(String name, String character) {
    }
}
