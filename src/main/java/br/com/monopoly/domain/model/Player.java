package br.com.monopoly.domain.model;

import br.com.monopoly.domain.pattern.state.ActiveState;
import br.com.monopoly.domain.pattern.state.BankruptState;
import br.com.monopoly.domain.pattern.state.PlayerState;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class Player {

    private final String id;
    private final String name;
    private final String character;
    private BigDecimal balance;
    private int position;
    private final List<Property> properties;
    private PlayerState state;
    private int prisonTurns;

    public Player(String name, String character, BigDecimal initialBalance) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.character = character;
        this.balance = initialBalance;
        this.position = 0;
        this.properties = new ArrayList<>();
        this.state = new ActiveState();
        this.prisonTurns = 0;
    }

    public boolean canAfford(BigDecimal amount) {
        return balance.compareTo(amount) >= 0;
    }

    public void credit(BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Valor de credito nao pode ser negativo.");
        }
        this.balance = this.balance.add(amount);
    }

    public void debit(BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Valor de debito nao pode ser negativo.");
        }
        if (!canAfford(amount)) {
            throw new IllegalStateException("Saldo insuficiente para " + name);
        }
        this.balance = this.balance.subtract(amount);
    }

    public void addProperty(Property property) {
        if (!properties.contains(property)) {
            properties.add(property);
        }
        property.setOwner(this);
    }

    public void removeProperty(Property property) {
        properties.remove(property);
        if (property.getOwner() == this) {
            property.setOwner(null);
        }
    }

    public int countCompanies() {
        return (int) properties.stream()
                .filter(p -> p.getType() == PropertyType.EMPRESA)
                .count();
    }

    public BigDecimal getTotalLiquidationValue() {
        return properties.stream()
                .map(Property::getLiquidationValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal calculateNetWorth() {
        BigDecimal propertiesValue = properties.stream()
                .map(p -> p.getPurchasePrice().add(
                        p.getUpgradeCost().multiply(BigDecimal.valueOf(p.getUpgradeLevel()))
                ))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return balance.add(propertiesValue);
    }

    public void declareBankruptcy() {
        for (Property property : new ArrayList<>(properties)) {
            property.resetForBank();
        }
        properties.clear();
        this.balance = BigDecimal.ZERO;
        this.state = new BankruptState();
    }

    public boolean isBankrupt() {
        return !state.isSolvent();
    }

    public void incrementPrisonTurns() {
        this.prisonTurns++;
    }

    public void resetPrisonTurns() {
        this.prisonTurns = 0;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCharacter() {
        return character;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public int getPosition() {
        return position;
    }

    public void setPosition(int position) {
        this.position = position;
    }

    public List<Property> getProperties() {
        return Collections.unmodifiableList(properties);
    }

    public PlayerState getState() {
        return state;
    }

    public void setState(PlayerState state) {
        this.state = state;
    }

    public int getPrisonTurns() {
        return prisonTurns;
    }
}
