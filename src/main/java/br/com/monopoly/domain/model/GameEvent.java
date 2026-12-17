package br.com.monopoly.domain.model;

import java.time.Instant;

public record GameEvent(
        GameEventType type,
        String message,
        String playerId,
        Instant timestamp
) {
    public static GameEvent of(GameEventType type, String message, String playerId) {
        return new GameEvent(type, message, playerId, Instant.now());
    }
}
