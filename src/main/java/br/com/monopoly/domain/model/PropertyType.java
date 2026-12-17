package br.com.monopoly.domain.model;

public enum PropertyType {
    TERRENO(true),
    BAIRRO(true),
    ESTABELECIMENTO_COMERCIAL(true),
    EMPRESA(false);

    private final boolean upgradeable;

    PropertyType(boolean upgradeable) {
        this.upgradeable = upgradeable;
    }

    public boolean isUpgradeable() {
        return upgradeable;
    }
}
