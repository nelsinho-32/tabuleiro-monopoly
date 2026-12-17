package br.com.monopoly.dominio.padrao.factory;

import br.com.monopoly.dominio.modelo.ContextoJogo;
import br.com.monopoly.dominio.modelo.Jogador;

public class CasaInicio extends CasaTabuleiro {

    public CasaInicio(int indice, String nome) {
        super(indice, nome, "INICIO");
    }

    @Override
    protected void aplicarEfeito(ContextoJogo contexto, Jogador jogador) {
    }
}
