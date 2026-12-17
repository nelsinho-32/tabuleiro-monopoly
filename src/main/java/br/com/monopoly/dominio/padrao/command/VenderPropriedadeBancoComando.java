package br.com.monopoly.dominio.padrao.command;

import br.com.monopoly.dominio.modelo.ContextoJogo;
import br.com.monopoly.dominio.modelo.Jogador;
import br.com.monopoly.dominio.modelo.Partida;
import br.com.monopoly.dominio.modelo.Propriedade;
import br.com.monopoly.dominio.modelo.TipoEventoJogo;

import java.math.BigDecimal;

public class VenderPropriedadeBancoComando implements ComandoJogo {

    private final ContextoJogo contexto;
    private final String propriedadeId;

    public VenderPropriedadeBancoComando(ContextoJogo contexto, String propriedadeId) {
        this.contexto = contexto;
        this.propriedadeId = propriedadeId;
    }

    @Override
    public ResultadoComando executar() {
        Partida partida = contexto.getPartida();
        if (partida.isEncerrada()) {
            return new ResultadoComando(false, "Partida ja encerrada.", partida);
        }

        Jogador jogador = partida.getJogadorAtual();
        Propriedade propriedade = partida.getTabuleiro().buscarPropriedadePorId(propriedadeId).orElse(null);
        if (propriedade == null || !jogador.equals(propriedade.getProprietario())) {
            return new ResultadoComando(false, "Propriedade nao pertence ao jogador atual.", partida);
        }

        BigDecimal valorLiquidacao = propriedade.obterValorLiquidacao();
        jogador.removerPropriedade(propriedade);
        propriedade.devolverParaBanco();
        jogador.creditar(valorLiquidacao);

        contexto.publicarEvento(
                TipoEventoJogo.PROPRIEDADE_VENDIDA,
                jogador.getNome() + " vendeu " + propriedade.getNome() + " ao banco por R$ " + valorLiquidacao,
                jogador.getId()
        );
        return new ResultadoComando(true, "Propriedade vendida ao banco.", partida);
    }
}
