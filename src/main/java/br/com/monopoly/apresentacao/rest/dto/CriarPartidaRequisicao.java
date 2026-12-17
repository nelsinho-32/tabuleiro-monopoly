package br.com.monopoly.apresentacao.rest.dto;

import java.math.BigDecimal;
import java.util.List;

public record CriarPartidaRequisicao(
        List<JogadorCadastroRequisicao> jogadores,
        BigDecimal saldoInicial,
        BigDecimal recompensaVolta,
        Integer maximoRodadas,
        Boolean usarVitoriaPorRodadas,
        Boolean embaralharOrdem
) {
    public record JogadorCadastroRequisicao(String nome, String personagem) {
    }
}
