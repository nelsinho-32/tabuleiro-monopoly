package br.com.monopoly.dominio.padrao.state;

import br.com.monopoly.dominio.modelo.EventoJogo;
import br.com.monopoly.dominio.modelo.Jogador;
import br.com.monopoly.dominio.modelo.Partida;
import br.com.monopoly.dominio.modelo.TipoEventoJogo;
import br.com.monopoly.dominio.padrao.observer.PublicadorEventosJogo;

public class EstadoPreso implements EstadoJogador {

    @Override
    public String getNome() {
        return "PRESO";
    }

    @Override
    public boolean podeLancarEMover() {
        return false;
    }

    @Override
    public boolean podePagarFianca() {
        return true;
    }

    @Override
    public boolean isSolvente() {
        return true;
    }

    @Override
    public void tratarTurnoBloqueado(Partida partida, Jogador jogador, PublicadorEventosJogo publicador) {
        jogador.incrementarTurnosPrisao();
        if (jogador.getTurnosPrisao() >= partida.getConfiguracao().getMaximoTurnosPrisao()) {
            jogador.zerarTurnosPrisao();
            jogador.setEstado(new EstadoAtivo());
            publicador.publicar(EventoJogo.criar(
                    TipoEventoJogo.TURNO_PRISAO_PERDIDO,
                    jogador.getNome() + " cumpriu a pena e esta livre para o proximo turno.",
                    jogador.getId()
            ));
            return;
        }
        publicador.publicar(EventoJogo.criar(
                TipoEventoJogo.TURNO_PRISAO_PERDIDO,
                jogador.getNome() + " esta na prisao e perdeu a vez ("
                        + jogador.getTurnosPrisao() + "/" + partida.getConfiguracao().getMaximoTurnosPrisao() + ").",
                jogador.getId()
        ));
    }
}
