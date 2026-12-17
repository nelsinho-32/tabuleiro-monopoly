package br.com.monopoly.dominio.padrao.factory;

import br.com.monopoly.dominio.modelo.ContextoJogo;
import br.com.monopoly.dominio.modelo.Jogador;
import br.com.monopoly.dominio.modelo.Propriedade;

import java.math.BigDecimal;

public class CasaPropriedade extends CasaTabuleiro {

    private final Propriedade propriedade;

    public CasaPropriedade(int indice, Propriedade propriedade) {
        super(indice, propriedade.getNome(), "PROPRIEDADE");
        this.propriedade = propriedade;
    }

    @Override
    protected void aplicarEfeito(ContextoJogo contexto, Jogador jogador) {
        if (propriedade.getProprietario() == null) {
            if (propriedade.isCompravel()) {
                contexto.marcarPropriedadeParaCompra(propriedade);
            }
            return;
        }
        if (propriedade.getProprietario().equals(jogador)) {
            return;
        }
        Jogador proprietario = propriedade.getProprietario();
        BigDecimal aluguel = propriedade.calcularAluguel(
                contexto.getUltimoLancamento(),
                proprietario.contarEmpresas()
        );
        contexto.cobrarJogador(jogador, proprietario, aluguel, "Aluguel de " + propriedade.getNome());
    }

    public Propriedade getPropriedade() {
        return propriedade;
    }
}
