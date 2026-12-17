package br.com.monopoly.domain.pattern.strategy;

import br.com.monopoly.domain.model.DiceRoll;
import br.com.monopoly.domain.model.Property;

import java.math.BigDecimal;

public class FixedRentStrategy implements RentCalculationStrategy {

    @Override
    public BigDecimal calculateRent(Property property, DiceRoll lastRoll, int ownerCompanyCount) {
        return property.getBaseRent();
    }
}
