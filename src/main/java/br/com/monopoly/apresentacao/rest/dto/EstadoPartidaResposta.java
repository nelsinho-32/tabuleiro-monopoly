package br.com.monopoly.apresentacao.rest.dto;

import br.com.monopoly.dominio.modelo.EventoJogo;
import br.com.monopoly.dominio.modelo.Jogador;
import br.com.monopoly.dominio.modelo.Partida;
import br.com.monopoly.dominio.modelo.Propriedade;
import br.com.monopoly.dominio.modelo.ResultadoDados;
import br.com.monopoly.dominio.padrao.factory.CasaPropriedade;
import br.com.monopoly.dominio.padrao.factory.CasaTabuleiro;

import java.math.BigDecimal;
import java.util.List;

public record EstadoPartidaResposta(
        String partidaId,
        int rodada,
        boolean encerrada,
        String nomeVencedor,
        String jogadorAtualId,
        String nomeJogadorAtual,
        boolean dadosLancadosNoTurno,
        ResultadoDados ultimoLancamento,
        VisaoPropriedade propriedadePendenteCompra,
        List<VisaoJogador> jogadores,
        List<VisaoCasa> tabuleiro,
        List<EventoJogo> eventosRecentes
) {
    public record VisaoJogador(
            String id,
            String nome,
            String personagem,
            BigDecimal saldo,
            int posicao,
            String estado,
            BigDecimal patrimonioLiquido,
            List<VisaoPropriedade> propriedades
    ) {
    }

    public record VisaoPropriedade(
            String id,
            String nome,
            String tipo,
            BigDecimal precoCompra,
            BigDecimal aluguelBase,
            BigDecimal custoMelhoria,
            int nivelMelhoria,
            int maximoMelhorias,
            boolean compravel,
            boolean melhoravel,
            String proprietarioId,
            String nomeProprietario
    ) {
        public static VisaoPropriedade criar(Propriedade p) {
            if (p == null) {
                return null;
            }
            return new VisaoPropriedade(
                    p.getId(),
                    p.getNome(),
                    p.getTipo().name(),
                    p.getPrecoCompra(),
                    p.getAluguelBase(),
                    p.getCustoMelhoria(),
                    p.getNivelMelhoria(),
                    p.getMaximoMelhorias(),
                    p.isCompravel(),
                    p.isMelhoravel(),
                    p.getProprietario() != null ? p.getProprietario().getId() : null,
                    p.getProprietario() != null ? p.getProprietario().getNome() : null
            );
        }
    }

    public record VisaoCasa(
            int indice,
            String nome,
            String tipoCasa,
            VisaoPropriedade propriedade
    ) {
        public static VisaoCasa criar(CasaTabuleiro casa) {
            VisaoPropriedade visaoProp = casa instanceof CasaPropriedade cp
                    ? VisaoPropriedade.criar(cp.getPropriedade())
                    : null;
            return new VisaoCasa(casa.getIndice(), casa.getNome(), casa.getTipoCasa(), visaoProp);
        }
    }

    public static EstadoPartidaResposta criar(Partida partida) {
        List<VisaoJogador> visaoJogadores = partida.getJogadores().stream()
                .map(j -> new VisaoJogador(
                        j.getId(),
                        j.getNome(),
                        j.getPersonagem(),
                        j.getSaldo(),
                        j.getPosicao(),
                        j.getEstado().getNome(),
                        j.calcularPatrimonioLiquido(),
                        j.getPropriedades().stream().map(VisaoPropriedade::criar).toList()
                ))
                .toList();

        List<VisaoCasa> visaoCasas = partida.getTabuleiro().getCasas().stream()
                .map(VisaoCasa::criar)
                .toList();

        List<EventoJogo> eventos = partida.getHistoricoEventos();
        int indiceInicio = Math.max(0, eventos.size() - 15);
        List<EventoJogo> recentes = eventos.subList(indiceInicio, eventos.size());

        Jogador atual = partida.getJogadorAtual();
        return new EstadoPartidaResposta(
                partida.getId(),
                partida.getRodada(),
                partida.isEncerrada(),
                partida.getVencedor() != null ? partida.getVencedor().getNome() : null,
                atual != null ? atual.getId() : null,
                atual != null ? atual.getNome() : null,
                partida.isDadosLancadosNoTurno(),
                partida.getUltimoLancamento(),
                VisaoPropriedade.criar(partida.getPropriedadePendenteCompra()),
                visaoJogadores,
                visaoCasas,
                recentes
        );
    }
}
