package br.com.monopoly.dominio.padrao.strategy;

import br.com.monopoly.dominio.modelo.Jogador;
import br.com.monopoly.dominio.modelo.Partida;

public interface EstrategiaCondicaoVitoria {
    boolean isPartidaEncerrada(Partida partida);

    Jogador determinarVencedor(Partida partida);
}
