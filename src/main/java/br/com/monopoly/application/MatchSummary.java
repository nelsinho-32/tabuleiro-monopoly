package br.com.monopoly.application;

import java.util.List;

public record MatchSummary(
        String matchId,
        boolean finished,
        int totalRounds,
        String winnerName,
        String winnerCharacter,
        List<PlayerRanking> ranking
) {
}
