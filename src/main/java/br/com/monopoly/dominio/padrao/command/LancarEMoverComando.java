package br.com.monopoly.dominio.padrao.command;

import br.com.monopoly.dominio.modelo.ContextoJogo;
import br.com.monopoly.dominio.modelo.Jogador;
import br.com.monopoly.dominio.modelo.Partida;
import br.com.monopoly.dominio.modelo.ResultadoDados;
import br.com.monopoly.dominio.modelo.Tabuleiro;
import br.com.monopoly.dominio.modelo.TipoEventoJogo;
import br.com.monopoly.dominio.padrao.factory.CasaTabuleiro;

public class LancarEMoverComando implements ComandoJogo {

    private final ContextoJogo contexto;

    public LancarEMoverComando(ContextoJogo contexto) {
        this.contexto = contexto;
    }

    @Override
    public ResultadoComando executar() {
        Partida partida = contexto.getPartida();
        if (partida.isEncerrada()) {
            return new ResultadoComando(false, "Partida ja encerrada.", partida);
        }

        Jogador jogador = partida.getJogadorAtual();
        if (!jogador.getEstado().podeLancarEMover()) {
            jogador.getEstado().tratarTurnoBloqueado(partida, jogador, partida.getPublicadorEventos());
            partida.setDadosLancadosNoTurno(true);
            return new ResultadoComando(true, "Jogador bloqueado neste turno (" + jogador.getEstado().getNome() + ").", partida);
        }

        if (partida.isDadosLancadosNoTurno()) {
            return new ResultadoComando(false, "Dados ja foram lancados neste turno.", partida);
        }

        ResultadoDados lancamento = partida.getDados().lancar();
        partida.setUltimoLancamento(lancamento);
        partida.setDadosLancadosNoTurno(true);

        contexto.publicarEvento(
                TipoEventoJogo.DADOS_LANCADOS,
                jogador.getNome() + " lancou os dados: " + lancamento.dado1() + " + " + lancamento.dado2() + " = " + lancamento.total(),
                jogador.getId()
        );

        Tabuleiro.ResultadoMovimento movimento = partida.getTabuleiro()
                .calcularMovimento(jogador.getPosicao(), lancamento.total());
        jogador.setPosicao(movimento.novaPosicao());

        if (movimento.completouVolta()) {
            contexto.recompensarJogador(
                    jogador,
                    partida.getConfiguracao().getRecompensaVolta(),
                    TipoEventoJogo.VOLTA_COMPLETADA,
                    "Completou uma volta no tabuleiro"
            );
        }

        CasaTabuleiro casaDestino = partida.getTabuleiro().obterCasa(movimento.novaPosicao());
        casaDestino.aoCair(contexto, jogador);

        return new ResultadoComando(true, "Jogada realizada com sucesso.", partida);
    }
}
