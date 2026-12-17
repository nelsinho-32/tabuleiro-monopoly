package br.com.monopoly.domain.model;

import java.util.concurrent.ThreadLocalRandom;

public class RandomDice implements Dice {

    @Override
    public DiceRoll roll() {
        int die1 = ThreadLocalRandom.current().nextInt(1, 7);
        int die2 = ThreadLocalRandom.current().nextInt(1, 7);
        return new DiceRoll(die1, die2);
    }
}
