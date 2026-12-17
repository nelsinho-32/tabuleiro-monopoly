package br.com.monopoly.dominio.padrao.factory;

import br.com.monopoly.dominio.modelo.ContextoJogo;
import br.com.monopoly.dominio.modelo.Jogador;
import br.com.monopoly.dominio.modelo.TipoEventoJogo;

public abstract class CasaTabuleiro {

    private final int indice;
    private final String nome;
    private final String tipoCasa;

    protected CasaTabuleiro(int indice, String nome, String tipoCasa) {
        this.indice = indice;
        this.nome = nome;
        this.tipoCasa = tipoCasa;
    }

    public final void aoCair(ContextoJogo contexto, Jogador jogador) {
        contexto.publicarEvento(
                TipoEventoJogo.JOGADOR_MOVIDO,
                jogador.getNome() + " parou na casa [" + indice + "] " + nome + " (" + tipoCasa + ").",
                jogador.getId()
        );
        aplicarEfeito(contexto, jogador);
    }

    protected abstract void aplicarEfeito(ContextoJogo contexto, Jogador jogador);

    public int getIndice() {
        return indice;
    }

    public String getNome() {
        return nome;
    }

    public String getTipoCasa() {
        return tipoCasa;
    }
}
