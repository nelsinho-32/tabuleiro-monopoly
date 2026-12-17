package br.com.monopoly.domain.pattern.factory;

import br.com.monopoly.domain.model.GameContext;
import br.com.monopoly.domain.model.Player;

import java.math.BigDecimal;

public class TaxSpace extends BoardSpace {

    private final BigDecimal taxAmount;

    public TaxSpace(int index, String name, BigDecimal taxAmount) {
        super(index, name, "IMPOSTOS");
        this.taxAmount = taxAmount;
    }

    @Override
    protected void applyEffect(GameContext context, Player player) {
        context.chargePlayer(player, null, taxAmount, "Imposto: " + getName());
    }

    public BigDecimal getTaxAmount() {
        return taxAmount;
    }
}
