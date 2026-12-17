package br.com.monopoly.domain.model;

import br.com.monopoly.domain.pattern.strategy.LastSolventPlayerStrategy;
import br.com.monopoly.domain.pattern.strategy.VictoryConditionStrategy;

import java.math.BigDecimal;

public class GameConfig {

    private final BigDecimal initialBalance;
    private final BigDecimal lapReward;
    private final BigDecimal bailAmount;
    private final int maxPrisonTurns;
    private final int maxRounds;
    private final VictoryConditionStrategy victoryStrategy;

    private GameConfig(Builder builder) {
        this.initialBalance = builder.initialBalance;
        this.lapReward = builder.lapReward;
        this.bailAmount = builder.bailAmount;
        this.maxPrisonTurns = builder.maxPrisonTurns;
        this.maxRounds = builder.maxRounds;
        this.victoryStrategy = builder.victoryStrategy;
    }

    public static Builder builder() {
        return new Builder();
    }

    public BigDecimal getInitialBalance() {
        return initialBalance;
    }

    public BigDecimal getLapReward() {
        return lapReward;
    }

    public BigDecimal getBailAmount() {
        return bailAmount;
    }

    public int getMaxPrisonTurns() {
        return maxPrisonTurns;
    }

    public int getMaxRounds() {
        return maxRounds;
    }

    public VictoryConditionStrategy getVictoryStrategy() {
        return victoryStrategy;
    }

    public static class Builder {
        private BigDecimal initialBalance = new BigDecimal("1500");
        private BigDecimal lapReward = new BigDecimal("200");
        private BigDecimal bailAmount = new BigDecimal("100");
        private int maxPrisonTurns = 2;
        private int maxRounds = 30;
        private VictoryConditionStrategy victoryStrategy = new LastSolventPlayerStrategy();

        public Builder initialBalance(BigDecimal initialBalance) {
            this.initialBalance = initialBalance;
            return this;
        }

        public Builder lapReward(BigDecimal lapReward) {
            this.lapReward = lapReward;
            return this;
        }

        public Builder bailAmount(BigDecimal bailAmount) {
            this.bailAmount = bailAmount;
            return this;
        }

        public Builder maxPrisonTurns(int maxPrisonTurns) {
            this.maxPrisonTurns = maxPrisonTurns;
            return this;
        }

        public Builder maxRounds(int maxRounds) {
            this.maxRounds = maxRounds;
            return this;
        }

        public Builder victoryStrategy(VictoryConditionStrategy victoryStrategy) {
            this.victoryStrategy = victoryStrategy;
            return this;
        }

        public GameConfig build() {
            return new GameConfig(this);
        }
    }
}
