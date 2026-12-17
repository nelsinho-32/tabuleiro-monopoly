package br.com.monopoly.domain.pattern.observer;

import br.com.monopoly.domain.model.GameEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class InMemoryEventHistoryListener implements GameEventListener {

    private final List<GameEvent> events = new ArrayList<>();

    @Override
    public void onEvent(GameEvent event) {
        events.add(event);
    }

    public List<GameEvent> getEvents() {
        return Collections.unmodifiableList(events);
    }
}
