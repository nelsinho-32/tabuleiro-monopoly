package br.com.monopoly.aplicacao;

import java.math.BigDecimal;

public record ClassificacaoJogador(
        int colocacao,
        String jogadorId,
        String nome,
        String personagem,
        BigDecimal saldo,
        BigDecimal patrimonioLiquido,
        int quantidadePropriedades,
        String status
) {
}
