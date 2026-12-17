package br.com.monopoly.dominio.padrao.command;

import br.com.monopoly.dominio.modelo.ContextoJogo;
import br.com.monopoly.dominio.modelo.Jogador;
import br.com.monopoly.dominio.modelo.Partida;
import br.com.monopoly.dominio.modelo.Propriedade;
import br.com.monopoly.dominio.modelo.TipoEventoJogo;

public class ComprarPropriedadeComando implements ComandoJogo {

    private final ContextoJogo contexto;

    public ComprarPropriedadeComando(ContextoJogo contexto) {
        this.contexto = contexto;
    }

    @Override
    public ResultadoComando executar() {
        Partida partida = contexto.getPartida();
        if (partida.isEncerrada()) {
            return new ResultadoComando(false, "Partida ja encerrada.", partida);
        }

        Jogador jogador = partida.getJogadorAtual();
        Propriedade propriedade = partida.getPropriedadePendenteCompra();
        if (propriedade == null) {
            return new ResultadoComando(false, "Nenhuma propriedade disponivel para compra neste turno.", partida);
        }
        if (propriedade.getProprietario() != null || !propriedade.isCompravel()) {
            return new ResultadoComando(false, "Propriedade indisponivel para aquisicao.", partida);
        }
        if (!jogador.podePagar(propriedade.getPrecoCompra())) {
            return new ResultadoComando(false, "Saldo insuficiente para comprar " + propriedade.getNome() + ".", partida);
        }

        jogador.debitar(propriedade.getPrecoCompra());
        jogador.adicionarPropriedade(propriedade);
        partida.setPropriedadePendenteCompra(null);

        contexto.publicarEvento(
                TipoEventoJogo.PROPRIEDADE_COMPRADA,
                jogador.getNome() + " comprou " + propriedade.getNome() + " por R$ " + propriedade.getPrecoCompra(),
                jogador.getId()
        );
        return new ResultadoComando(true, "Propriedade adquirida com sucesso.", partida);
    }
}
