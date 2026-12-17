package br.com.monopoly.dominio.padrao.observer;

import br.com.monopoly.dominio.modelo.EventoJogo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HistoricoEventosMemoria implements OuvinteEventoJogo {

    private final List<EventoJogo> eventos = new ArrayList<>();

    @Override
    public void aoReceberEvento(EventoJogo evento) {
        eventos.add(evento);
    }

    public List<EventoJogo> getEventos() {
        return Collections.unmodifiableList(eventos);
    }
}
