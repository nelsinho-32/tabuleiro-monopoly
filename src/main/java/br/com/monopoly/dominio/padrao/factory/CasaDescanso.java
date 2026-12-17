package br.com.monopoly.dominio.padrao.factory;

import br.com.monopoly.dominio.modelo.ContextoJogo;
import br.com.monopoly.dominio.modelo.Jogador;

public class CasaDescanso extends CasaTabuleiro {

    public CasaDescanso(int indice, String nome) {
        super(indice, nome, "DESCANSO");
    }

    @Override
    protected void aplicarEfeito(ContextoJogo contexto, Jogador jogador) {
    }
}
