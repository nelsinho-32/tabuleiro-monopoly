package br.com.monopoly.domain.pattern.strategy;

import br.com.monopoly.domain.model.DiceRoll;
import br.com.monopoly.domain.model.Property;

import java.math.BigDecimal;

public class CompanyRentStrategy implements RentCalculationStrategy {

    @Override
    public BigDecimal calculateRent(Property property, DiceRoll lastRoll, int ownerCompanyCount) {
        int diceTotal = lastRoll != null ? lastRoll.total() : 7;
        int companies = Math.max(1, ownerCompanyCount);
        return property.getBaseRent()
                .multiply(BigDecimal.valueOf(diceTotal))
                .multiply(BigDecimal.valueOf(companies));
    }
}
