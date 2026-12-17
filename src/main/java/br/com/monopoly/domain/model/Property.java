package br.com.monopoly.domain.model;

import br.com.monopoly.domain.pattern.strategy.RentCalculationStrategy;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

public class Property {

    private final String id;
    private final String name;
    private final PropertyType type;
    private final BigDecimal purchasePrice;
    private final BigDecimal baseRent;
    private final BigDecimal upgradeCost;
    private final int maxUpgrades;
    private final boolean purchasable;
    private final RentCalculationStrategy rentStrategy;
    private Player owner;
    private int upgradeLevel;

    public Property(
            String name,
            PropertyType type,
            BigDecimal purchasePrice,
            BigDecimal baseRent,
            BigDecimal upgradeCost,
            int maxUpgrades,
            boolean purchasable,
            RentCalculationStrategy rentStrategy
    ) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.type = type;
        this.purchasePrice = purchasePrice;
        this.baseRent = baseRent;
        this.upgradeCost = upgradeCost;
        this.maxUpgrades = maxUpgrades;
        this.purchasable = purchasable;
        this.rentStrategy = rentStrategy;
        this.upgradeLevel = 0;
    }

    public BigDecimal calculateRent(DiceRoll lastRoll, int ownerCompanyCount) {
        return rentStrategy.calculateRent(this, lastRoll, ownerCompanyCount);
    }

    public boolean canUpgrade() {
        return type.isUpgradeable() && owner != null && upgradeLevel < maxUpgrades;
    }

    public void upgrade() {
        if (!canUpgrade()) {
            throw new IllegalStateException("Propriedade nao pode ser melhorada.");
        }
        this.upgradeLevel++;
    }

    public BigDecimal getLiquidationValue() {
        BigDecimal baseSale = purchasePrice.multiply(new BigDecimal("0.50"));
        BigDecimal upgradesSale = upgradeCost
                .multiply(BigDecimal.valueOf(upgradeLevel))
                .multiply(new BigDecimal("0.50"));
        return baseSale.add(upgradesSale).setScale(2, RoundingMode.HALF_UP);
    }

    public void resetForBank() {
        this.owner = null;
        this.upgradeLevel = 0;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public PropertyType getType() {
        return type;
    }

    public BigDecimal getPurchasePrice() {
        return purchasePrice;
    }

    public BigDecimal getBaseRent() {
        return baseRent;
    }

    public BigDecimal getUpgradeCost() {
        return upgradeCost;
    }

    public int getMaxUpgrades() {
        return maxUpgrades;
    }

    public boolean isPurchasable() {
        return purchasable;
    }

    public boolean isUpgradeable() {
        return type.isUpgradeable();
    }

    public Player getOwner() {
        return owner;
    }

    public void setOwner(Player owner) {
        this.owner = owner;
    }

    public int getUpgradeLevel() {
        return upgradeLevel;
    }
}
