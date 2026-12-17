package br.com.monopoly.dominio.modelo;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BaralhoSorte {

    private final List<CartaSorte> cartas;
    private int indice;

    public BaralhoSorte(List<CartaSorte> cartas) {
        this.cartas = new ArrayList<>(cartas);
        this.indice = 0;
    }

    public static BaralhoSorte criarPadrao() {
        List<CartaSorte> cartasPadrao = new ArrayList<>(List.of(
                new CartaSorte(
                        "Restituicao do Imposto de Renda: receba R$ 150.",
                        (ctx, j) -> ctx.recompensarJogador(j, new BigDecimal("150"), TipoEventoJogo.CARTA_SORTE_RETIRADA, "Restituicao de IR")
                ),
                new CartaSorte(
                        "Multa de transito: pague R$ 100 ao banco.",
                        (ctx, j) -> ctx.cobrarJogador(j, null, new BigDecimal("100"), "Multa de transito")
                ),
                new CartaSorte(
                        "Dividendos empresariais: receba R$ 200.",
                        (ctx, j) -> ctx.recompensarJogador(j, new BigDecimal("200"), TipoEventoJogo.CARTA_SORTE_RETIRADA, "Dividendos empresariais")
                ),
                new CartaSorte(
                        "Reforma emergencial: pague R$ 150 ao banco.",
                        (ctx, j) -> ctx.cobrarJogador(j, null, new BigDecimal("150"), "Reforma emergencial")
                ),
                new CartaSorte(
                        "Premio na loteria local: receba R$ 250.",
                        (ctx, j) -> ctx.recompensarJogador(j, new BigDecimal("250"), TipoEventoJogo.CARTA_SORTE_RETIRADA, "Premio na loteria")
                ),
                new CartaSorte(
                        "Ordem judicial: va direto para a Prisao.",
                        (ctx, j) -> ctx.enviarParaPrisao(j, "Ordem judicial de Sorte ou Reves")
                )
        ));
        Collections.shuffle(cartasPadrao);
        return new BaralhoSorte(cartasPadrao);
    }

    public CartaSorte retirar() {
        if (cartas.isEmpty()) {
            throw new IllegalStateException("Baralho de Sorte ou Reves vazio.");
        }
        CartaSorte carta = cartas.get(indice);
        indice = (indice + 1) % cartas.size();
        return carta;
    }
}
