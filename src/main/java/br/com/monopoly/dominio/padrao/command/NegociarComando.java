package br.com.monopoly.dominio.padrao.command;

import br.com.monopoly.dominio.modelo.ContextoJogo;
import br.com.monopoly.dominio.modelo.Jogador;
import br.com.monopoly.dominio.modelo.Partida;
import br.com.monopoly.dominio.modelo.PropostaNegociacao;
import br.com.monopoly.dominio.modelo.Propriedade;
import br.com.monopoly.dominio.modelo.TipoEventoJogo;

import java.math.BigDecimal;

public class NegociarComando implements ComandoJogo {

    private final ContextoJogo contexto;
    private final PropostaNegociacao proposta;

    public NegociarComando(ContextoJogo contexto, PropostaNegociacao proposta) {
        this.contexto = contexto;
        this.proposta = proposta;
    }

    @Override
    public ResultadoComando executar() {
        Partida partida = contexto.getPartida();
        if (partida.isEncerrada()) {
            return new ResultadoComando(false, "Partida ja encerrada.", partida);
        }
        if (!proposta.isAceitaPeloDestinatario()) {
            return new ResultadoComando(false, "Negociacao requer aceite de ambos os jogadores.", partida);
        }

        Jogador proponente = proposta.getProponente();
        Jogador destinatario = proposta.getDestinatario();
        if (proponente == null || destinatario == null || proponente.equals(destinatario)) {
            return new ResultadoComando(false, "Jogadores invalidos para negociacao.", partida);
        }
        if (proponente.isFalido() || destinatario.isFalido()) {
            return new ResultadoComando(false, "Jogadores falidos nao podem negociar.", partida);
        }

        BigDecimal dinheiroOfertado = proposta.getDinheiroOfertado();
        BigDecimal dinheiroSolicitado = proposta.getDinheiroSolicitado();
        if (dinheiroOfertado.compareTo(BigDecimal.ZERO) < 0 || dinheiroSolicitado.compareTo(BigDecimal.ZERO) < 0) {
            return new ResultadoComando(false, "Valores monetarios nao podem ser negativos.", partida);
        }
        boolean possuiItens = !proposta.getPropriedadesOfertadas().isEmpty()
                || !proposta.getPropriedadesSolicitadas().isEmpty()
                || dinheiroOfertado.compareTo(BigDecimal.ZERO) > 0
                || dinheiroSolicitado.compareTo(BigDecimal.ZERO) > 0;
        if (!possuiItens) {
            return new ResultadoComando(false, "Negociacao deve envolver propriedades ou valores.", partida);
        }
        if (!proponente.podePagar(dinheiroOfertado) || !destinatario.podePagar(dinheiroSolicitado)) {
            return new ResultadoComando(false, "Saldo insuficiente para concluir a negociacao.", partida);
        }

        for (Propriedade p : proposta.getPropriedadesOfertadas()) {
            if (!proponente.equals(p.getProprietario())) {
                return new ResultadoComando(false, "Propriedade ofertada nao pertence ao proponente: " + p.getNome(), partida);
            }
        }
        for (Propriedade p : proposta.getPropriedadesSolicitadas()) {
            if (!destinatario.equals(p.getProprietario())) {
                return new ResultadoComando(false, "Propriedade solicitada nao pertence ao destinatario: " + p.getNome(), partida);
            }
        }

        if (dinheiroOfertado.compareTo(BigDecimal.ZERO) > 0) {
            proponente.debitar(dinheiroOfertado);
            destinatario.creditar(dinheiroOfertado);
        }
        if (dinheiroSolicitado.compareTo(BigDecimal.ZERO) > 0) {
            destinatario.debitar(dinheiroSolicitado);
            proponente.creditar(dinheiroSolicitado);
        }

        for (Propriedade p : proposta.getPropriedadesOfertadas()) {
            proponente.removerPropriedade(p);
            destinatario.adicionarPropriedade(p);
        }
        for (Propriedade p : proposta.getPropriedadesSolicitadas()) {
            destinatario.removerPropriedade(p);
            proponente.adicionarPropriedade(p);
        }

        contexto.publicarEvento(
                TipoEventoJogo.NEGOCIACAO_EXECUTADA,
                "Negociacao concluida entre " + proponente.getNome() + " e " + destinatario.getNome() + ".",
                proponente.getId()
        );
        return new ResultadoComando(true, "Negociacao realizada com sucesso.", partida);
    }
}
