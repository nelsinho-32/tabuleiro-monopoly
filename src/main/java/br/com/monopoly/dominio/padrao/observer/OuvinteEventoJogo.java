package br.com.monopoly.dominio.padrao.observer;

import br.com.monopoly.dominio.modelo.EventoJogo;

public interface OuvinteEventoJogo {
    void aoReceberEvento(EventoJogo evento);
}
