package br.com.monopoly.dominio.modelo;

import java.util.function.BiConsumer;

public class CartaSorte {

    private final String descricao;
    private final BiConsumer<ContextoJogo, Jogador> efeito;

    public CartaSorte(String descricao, BiConsumer<ContextoJogo, Jogador> efeito) {
        this.descricao = descricao;
        this.efeito = efeito;
    }

    public void aplicar(ContextoJogo contexto, Jogador jogador) {
        contexto.publicarEvento(
                TipoEventoJogo.CARTA_SORTE_RETIRADA,
                jogador.getNome() + " tirou carta: " + descricao,
                jogador.getId()
        );
        efeito.accept(contexto, jogador);
    }

    public String getDescricao() {
        return descricao;
    }
}
