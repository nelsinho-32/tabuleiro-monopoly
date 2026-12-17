package br.com.monopoly.domain.pattern.strategy;

import br.com.monopoly.domain.model.DiceRoll;
import br.com.monopoly.domain.model.Property;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class UpgradedRentStrategy implements RentCalculationStrategy {

    private static final BigDecimal UPGRADE_MULTIPLIER = new BigDecimal("0.75");

    @Override
    public BigDecimal calculateRent(Property property, DiceRoll lastRoll, int ownerCompanyCount) {
        BigDecimal factor = BigDecimal.ONE.add(
                UPGRADE_MULTIPLIER.multiply(BigDecimal.valueOf(property.getUpgradeLevel()))
        );
        return property.getBaseRent().multiply(factor).setScale(2, RoundingMode.HALF_UP);
    }
}
