package br.com.monopoly.dominio.modelo;

public enum TipoPropriedade {
    TERRENO(true),
    BAIRRO(true),
    ESTABELECIMENTO_COMERCIAL(true),
    EMPRESA(false);

    private final boolean melhoravel;

    TipoPropriedade(boolean melhoravel) {
        this.melhoravel = melhoravel;
    }

    public boolean isMelhoravel() {
        return melhoravel;
    }
}
