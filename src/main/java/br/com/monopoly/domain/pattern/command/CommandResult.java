package br.com.monopoly.domain.pattern.command;

import br.com.monopoly.domain.model.GameMatch;

public record CommandResult(boolean success, String message, GameMatch match) {
}
