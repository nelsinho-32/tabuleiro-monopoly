package br.com.monopoly.domain.pattern.observer;

import br.com.monopoly.domain.model.GameEvent;

public class ConsoleEventLogger implements GameEventListener {

    @Override
    public void onEvent(GameEvent event) {
        System.out.printf("[%s] %s%n", event.type(), event.message());
    }
}
