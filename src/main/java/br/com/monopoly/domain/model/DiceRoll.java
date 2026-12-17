package br.com.monopoly.domain.model;

public record DiceRoll(int die1, int die2) {

    public int total() {
        return die1 + die2;
    }

    public boolean isDoubles() {
        return die1 == die2;
    }
}
