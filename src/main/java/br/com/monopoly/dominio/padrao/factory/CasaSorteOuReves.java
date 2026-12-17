package br.com.monopoly.dominio.padrao.factory;

import br.com.monopoly.dominio.modelo.CartaSorte;
import br.com.monopoly.dominio.modelo.ContextoJogo;
import br.com.monopoly.dominio.modelo.Jogador;

public class CasaSorteOuReves extends CasaTabuleiro {

    public CasaSorteOuReves(int indice, String nome) {
        super(indice, nome, "SORTE_OU_REVES");
    }

    @Override
    protected void aplicarEfeito(ContextoJogo contexto, Jogador jogador) {
        CartaSorte carta = contexto.retirarCartaSorte();
        carta.aplicar(contexto, jogador);
    }
}
