package br.com.monopoly.domain.pattern.observer;

import br.com.monopoly.domain.model.GameEvent;

public interface GameEventListener {
    void onEvent(GameEvent event);
}
