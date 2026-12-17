package br.com.monopoly.apresentacao.rest.dto;

import java.math.BigDecimal;
import java.util.List;

public record NegociacaoRequisicao(
        String proponenteId,
        String destinatarioId,
        List<String> propriedadesOfertadasIds,
        List<String> propriedadesSolicitadasIds,
        BigDecimal dinheiroOfertado,
        BigDecimal dinheiroSolicitado,
        boolean aceitaPeloDestinatario
) {
}
