package br.com.monopoly.dominio.padrao.factory;

import br.com.monopoly.dominio.modelo.ContextoJogo;
import br.com.monopoly.dominio.modelo.Jogador;

import java.math.BigDecimal;

public class CasaImpostos extends CasaTabuleiro {

    private final BigDecimal valorImposto;

    public CasaImpostos(int indice, String nome, BigDecimal valorImposto) {
        super(indice, nome, "IMPOSTOS");
        this.valorImposto = valorImposto;
    }

    @Override
    protected void aplicarEfeito(ContextoJogo contexto, Jogador jogador) {
        contexto.cobrarJogador(jogador, null, valorImposto, "Imposto: " + getNome());
    }

    public BigDecimal getValorImposto() {
        return valorImposto;
    }
}
