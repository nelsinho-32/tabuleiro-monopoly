package br.com.monopoly.dominio.padrao.command;

import br.com.monopoly.dominio.modelo.ContextoJogo;
import br.com.monopoly.dominio.modelo.Jogador;
import br.com.monopoly.dominio.modelo.Partida;
import br.com.monopoly.dominio.modelo.TipoEventoJogo;
import br.com.monopoly.dominio.padrao.state.EstadoAtivo;
import br.com.monopoly.dominio.padrao.state.EstadoPreso;

import java.math.BigDecimal;

public class PagarFiancaComando implements ComandoJogo {

    private final ContextoJogo contexto;

    public PagarFiancaComando(ContextoJogo contexto) {
        this.contexto = contexto;
    }

    @Override
    public ResultadoComando executar() {
        Partida partida = contexto.getPartida();
        if (partida.isEncerrada()) {
            return new ResultadoComando(false, "Partida ja encerrada.", partida);
        }

        Jogador jogador = partida.getJogadorAtual();
        if (!(jogador.getEstado() instanceof EstadoPreso)) {
            return new ResultadoComando(false, "Jogador nao esta preso.", partida);
        }
        if (partida.isDadosLancadosNoTurno()) {
            return new ResultadoComando(false, "Turno ja utilizado. Pague a fianca no proximo turno.", partida);
        }

        BigDecimal fianca = partida.getConfiguracao().getValorFianca();
        if (!jogador.podePagar(fianca)) {
            return new ResultadoComando(false, "Saldo insuficiente para pagar fianca.", partida);
        }

        jogador.debitar(fianca);
        jogador.zerarTurnosPrisao();
        jogador.setEstado(new EstadoAtivo());

        contexto.publicarEvento(
                TipoEventoJogo.FIANCA_PAGA,
                jogador.getNome() + " pagou fianca de R$ " + fianca + " e saiu da prisao.",
                jogador.getId()
        );
        return new ResultadoComando(true, "Fianca paga. Jogador livre para lancar os dados.", partida);
    }
}
