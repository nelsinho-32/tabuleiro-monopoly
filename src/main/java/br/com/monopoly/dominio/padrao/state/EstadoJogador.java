package br.com.monopoly.dominio.padrao.state;

import br.com.monopoly.dominio.modelo.Jogador;
import br.com.monopoly.dominio.modelo.Partida;
import br.com.monopoly.dominio.padrao.observer.PublicadorEventosJogo;

public interface EstadoJogador {
    String getNome();

    boolean podeLancarEMover();

    boolean podePagarFianca();

    boolean isSolvente();

    void tratarTurnoBloqueado(Partida partida, Jogador jogador, PublicadorEventosJogo publicador);
}
