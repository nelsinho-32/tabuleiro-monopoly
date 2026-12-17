package br.com.monopoly.dominio.modelo;

import java.math.BigDecimal;

public interface ContextoJogo {
    Partida getPartida();

    ResultadoDados getUltimoLancamento();

    void publicarEvento(TipoEventoJogo tipo, String mensagem, String jogadorId);

    void cobrarJogador(Jogador devedor, Jogador credor, BigDecimal valor, String motivo);

    void recompensarJogador(Jogador jogador, BigDecimal valor, TipoEventoJogo tipoEvento, String motivo);

    void enviarParaPrisao(Jogador jogador, String motivo);

    CartaSorte retirarCartaSorte();

    void marcarPropriedadeParaCompra(Propriedade propriedade);
}
