package br.com.monopoly.dominio.padrao.state;

import br.com.monopoly.dominio.modelo.Jogador;
import br.com.monopoly.dominio.modelo.Partida;
import br.com.monopoly.dominio.padrao.observer.PublicadorEventosJogo;

public class EstadoAtivo implements EstadoJogador {

    @Override
    public String getNome() {
        return "ATIVO";
    }

    @Override
    public boolean podeLancarEMover() {
        return true;
    }

    @Override
    public boolean podePagarFianca() {
        return false;
    }

    @Override
    public boolean isSolvente() {
        return true;
    }

    @Override
    public void tratarTurnoBloqueado(Partida partida, Jogador jogador, PublicadorEventosJogo publicador) {
    }
}
