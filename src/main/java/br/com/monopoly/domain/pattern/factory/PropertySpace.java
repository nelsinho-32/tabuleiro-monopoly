package br.com.monopoly.domain.pattern.factory;

import br.com.monopoly.domain.model.GameContext;
import br.com.monopoly.domain.model.Player;
import br.com.monopoly.domain.model.Property;

import java.math.BigDecimal;

public class PropertySpace extends BoardSpace {

    private final Property property;

    public PropertySpace(int index, Property property) {
        super(index, property.getName(), "PROPRIEDADE");
        this.property = property;
    }

    @Override
    protected void applyEffect(GameContext context, Player player) {
        if (property.getOwner() == null) {
            if (property.isPurchasable()) {
                context.markPropertyAvailableForPurchase(property);
            }
            return;
        }
        if (property.getOwner().equals(player)) {
            return;
        }
        Player owner = property.getOwner();
        BigDecimal rent = property.calculateRent(context.getLastRoll(), owner.countCompanies());
        context.chargePlayer(player, owner, rent, "Aluguel de " + property.getName());
    }

    public Property getProperty() {
        return property;
    }
}
