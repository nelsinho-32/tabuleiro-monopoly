package br.com.monopoly.dominio.padrao.observer;

import br.com.monopoly.dominio.modelo.EventoJogo;

import java.util.ArrayList;
import java.util.List;

public class PublicadorEventosJogo {

    private final List<OuvinteEventoJogo> ouvintes = new ArrayList<>();

    public void inscrever(OuvinteEventoJogo ouvinte) {
        if (ouvinte != null && !ouvintes.contains(ouvinte)) {
            ouvintes.add(ouvinte);
        }
    }

    public void desinscrever(OuvinteEventoJogo ouvinte) {
        ouvintes.remove(ouvinte);
    }

    public void publicar(EventoJogo evento) {
        for (OuvinteEventoJogo ouvinte : ouvintes) {
            ouvinte.aoReceberEvento(evento);
        }
    }
}
