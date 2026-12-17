package br.com.monopoly.dominio.padrao.factory;

import br.com.monopoly.dominio.modelo.ContextoJogo;
import br.com.monopoly.dominio.modelo.Jogador;

public class CasaPrisao extends CasaTabuleiro {

    public CasaPrisao(int indice, String nome) {
        super(indice, nome, "PRISAO");
    }

    @Override
    protected void aplicarEfeito(ContextoJogo contexto, Jogador jogador) {
        contexto.enviarParaPrisao(jogador, "Parou na casa de Prisao");
    }
}
