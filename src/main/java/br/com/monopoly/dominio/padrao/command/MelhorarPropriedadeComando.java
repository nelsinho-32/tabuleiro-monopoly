package br.com.monopoly.dominio.padrao.command;

import br.com.monopoly.dominio.modelo.ContextoJogo;
import br.com.monopoly.dominio.modelo.Jogador;
import br.com.monopoly.dominio.modelo.Partida;
import br.com.monopoly.dominio.modelo.Propriedade;
import br.com.monopoly.dominio.modelo.TipoEventoJogo;

public class MelhorarPropriedadeComando implements ComandoJogo {

    private final ContextoJogo contexto;
    private final String propriedadeId;

    public MelhorarPropriedadeComando(ContextoJogo contexto, String propriedadeId) {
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
        if (!propriedade.podeMelhorar()) {
            return new ResultadoComando(false, "Propriedade nao pode receber melhorias.", partida);
        }
        if (!jogador.podePagar(propriedade.getCustoMelhoria())) {
            return new ResultadoComando(false, "Saldo insuficiente para melhorar " + propriedade.getNome(), partida);
        }

        jogador.debitar(propriedade.getCustoMelhoria());
        propriedade.melhorar();

        contexto.publicarEvento(
                TipoEventoJogo.PROPRIEDADE_MELHORADA,
                jogador.getNome() + " melhorou " + propriedade.getNome() + " para o nivel " + propriedade.getNivelMelhoria(),
                jogador.getId()
        );
        return new ResultadoComando(true, "Melhoria realizada com sucesso.", partida);
    }
}
