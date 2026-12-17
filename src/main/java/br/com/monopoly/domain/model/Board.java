package br.com.monopoly.domain.model;

import br.com.monopoly.domain.pattern.factory.BoardSpace;
import br.com.monopoly.domain.pattern.factory.PropertySpace;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class Board {

    private final List<BoardSpace> spaces;

    public Board(List<BoardSpace> spaces) {
        if (spaces == null || spaces.isEmpty()) {
            throw new IllegalArgumentException("Tabuleiro deve possuir pelo menos uma casa.");
        }
        this.spaces = Collections.unmodifiableList(new ArrayList<>(spaces));
    }

    public BoardSpace getSpace(int index) {
        return spaces.get(index);
    }

    public int size() {
        return spaces.size();
    }

    public List<BoardSpace> getSpaces() {
        return spaces;
    }

    public MovementResult calculateMovement(int currentPosition, int steps) {
        int rawPosition = currentPosition + steps;
        boolean completedLap = rawPosition >= spaces.size();
        int newPosition = rawPosition % spaces.size();
        return new MovementResult(newPosition, completedLap);
    }

    public Optional<Property> findPropertyById(String propertyId) {
        return spaces.stream()
                .filter(PropertySpace.class::isInstance)
                .map(PropertySpace.class::cast)
                .map(PropertySpace::getProperty)
                .filter(p -> p.getId().equals(propertyId))
                .findFirst();
    }

    public int findPrisonIndex() {
        return spaces.stream()
                .filter(s -> "PRISAO".equals(s.getSpaceType()))
                .mapToInt(BoardSpace::getIndex)
                .findFirst()
                .orElse(0);
    }

    public record MovementResult(int newPosition, boolean completedLap) {
    }
}
