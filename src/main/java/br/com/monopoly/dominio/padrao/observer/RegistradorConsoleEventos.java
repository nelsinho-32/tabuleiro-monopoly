package br.com.monopoly.dominio.padrao.observer;

import br.com.monopoly.dominio.modelo.EventoJogo;

public class RegistradorConsoleEventos implements OuvinteEventoJogo {

    @Override
    public void aoReceberEvento(EventoJogo evento) {
        System.out.printf("[%s] %s%n", evento.tipo(), evento.mensagem());
    }
}
