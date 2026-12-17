package br.com.monopoly.dominio.modelo;

import java.time.Instant;

public record EventoJogo(
        TipoEventoJogo tipo,
        String mensagem,
        String jogadorId,
        Instant instante
) {
    public static EventoJogo criar(TipoEventoJogo tipo, String mensagem, String jogadorId) {
        return new EventoJogo(tipo, mensagem, jogadorId, Instant.now());
    }
}
