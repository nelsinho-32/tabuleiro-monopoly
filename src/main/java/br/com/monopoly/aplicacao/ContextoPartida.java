package br.com.monopoly.aplicacao;

import br.com.monopoly.dominio.modelo.CartaSorte;
import br.com.monopoly.dominio.modelo.ContextoJogo;
import br.com.monopoly.dominio.modelo.EventoJogo;
import br.com.monopoly.dominio.modelo.Jogador;
import br.com.monopoly.dominio.modelo.Partida;
import br.com.monopoly.dominio.modelo.Propriedade;
import br.com.monopoly.dominio.modelo.ResultadoDados;
import br.com.monopoly.dominio.modelo.TipoEventoJogo;
import br.com.monopoly.dominio.padrao.state.EstadoPreso;
import br.com.monopoly.dominio.padrao.strategy.EstrategiaCondicaoVitoria;

import java.math.BigDecimal;
import java.util.ArrayList;

public class ContextoPartida implements ContextoJogo {

    private final Partida partida;

    public ContextoPartida(Partida partida) {
        this.partida = partida;
    }

    @Override
    public Partida getPartida() {
        return partida;
    }

    @Override
    public ResultadoDados getUltimoLancamento() {
        return partida.getUltimoLancamento();
    }

    @Override
    public void publicarEvento(TipoEventoJogo tipo, String mensagem, String jogadorId) {
        partida.getPublicadorEventos().publicar(EventoJogo.criar(tipo, mensagem, jogadorId));
    }

    @Override
    public void cobrarJogador(Jogador devedor, Jogador credor, BigDecimal valor, String motivo) {
        if (valor.compareTo(BigDecimal.ZERO) <= 0 || devedor.isFalido()) {
            return;
        }

        if (!devedor.podePagar(valor)) {
            liquidarAtivosSePossivel(devedor, valor);
        }

        if (devedor.podePagar(valor)) {
            devedor.debitar(valor);
            if (credor != null) {
                credor.creditar(valor);
                publicarEvento(
                        TipoEventoJogo.ALUGUEL_PAGO,
                        devedor.getNome() + " pagou R$ " + valor + " para " + credor.getNome() + " (" + motivo + ").",
                        devedor.getId()
                );
            } else {
                publicarEvento(
                        TipoEventoJogo.IMPOSTO_PAGO,
                        devedor.getNome() + " pagou R$ " + valor + " ao banco (" + motivo + ").",
                        devedor.getId()
                );
            }
            return;
        }

        BigDecimal saldoRestante = devedor.getSaldo();
        if (credor != null && saldoRestante.compareTo(BigDecimal.ZERO) > 0) {
            credor.creditar(saldoRestante);
        }

        devedor.declararFalencia();
        publicarEvento(
                TipoEventoJogo.JOGADOR_FALIDO,
                devedor.getNome() + " faliu ao nao conseguir pagar R$ " + valor + " (" + motivo + ").",
                devedor.getId()
        );

        EstrategiaCondicaoVitoria estrategia = partida.getConfiguracao().getEstrategiaVitoria();
        if (estrategia.isPartidaEncerrada(partida)) {
            partida.encerrarPartida(estrategia.determinarVencedor(partida));
        }
    }

    private void liquidarAtivosSePossivel(Jogador devedor, BigDecimal valorAlvo) {
        BigDecimal maximoPossivel = devedor.getSaldo().add(devedor.obterValorTotalLiquidacao());
        if (maximoPossivel.compareTo(valorAlvo) < 0) {
            return;
        }
        for (Propriedade propriedade : new ArrayList<>(devedor.getPropriedades())) {
            if (devedor.podePagar(valorAlvo)) {
                break;
            }
            BigDecimal valor = propriedade.obterValorLiquidacao();
            devedor.removerPropriedade(propriedade);
            propriedade.devolverParaBanco();
            devedor.creditar(valor);
            publicarEvento(
                    TipoEventoJogo.PROPRIEDADE_VENDIDA,
                    devedor.getNome() + " liquidou " + propriedade.getNome() + " por R$ " + valor + " para cobrir divida.",
                    devedor.getId()
            );
        }
    }

    @Override
    public void recompensarJogador(Jogador jogador, BigDecimal valor, TipoEventoJogo tipoEvento, String motivo) {
        if (valor.compareTo(BigDecimal.ZERO) <= 0 || jogador.isFalido()) {
            return;
        }
        jogador.creditar(valor);
        publicarEvento(
                tipoEvento,
                jogador.getNome() + " recebeu R$ " + valor + " (" + motivo + ").",
                jogador.getId()
        );
    }

    @Override
    public void enviarParaPrisao(Jogador jogador, String motivo) {
        if (jogador.isFalido()) {
            return;
        }
        int indicePrisao = partida.getTabuleiro().encontrarIndicePrisao();
        jogador.setPosicao(indicePrisao);
        jogador.zerarTurnosPrisao();
        jogador.setEstado(new EstadoPreso());
        publicarEvento(
                TipoEventoJogo.ENVIADO_PRISAO,
                jogador.getNome() + " foi enviado para a Prisao (" + motivo + ").",
                jogador.getId()
        );
    }

    @Override
    public CartaSorte retirarCartaSorte() {
        return partida.getBaralho().retirar();
    }

    @Override
    public void marcarPropriedadeParaCompra(Propriedade propriedade) {
        partida.setPropriedadePendenteCompra(propriedade);
    }
}
