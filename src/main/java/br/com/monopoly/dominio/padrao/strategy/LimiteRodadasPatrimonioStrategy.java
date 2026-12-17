package br.com.monopoly.dominio.padrao.strategy;

import br.com.monopoly.dominio.modelo.Jogador;
import br.com.monopoly.dominio.modelo.Partida;

import java.util.Comparator;
import java.util.List;

public class LimiteRodadasPatrimonioStrategy implements EstrategiaCondicaoVitoria {

    @Override
    public boolean isPartidaEncerrada(Partida partida) {
        long solventes = partida.getJogadoresSolventes().size();
        return solventes <= 1 || partida.getRodada() > partida.getConfiguracao().getMaximoRodadas();
    }

    @Override
    public Jogador determinarVencedor(Partida partida) {
        List<Jogador> solventes = partida.getJogadoresSolventes();
        if (solventes.size() == 1) {
            return solventes.get(0);
        }
        return solventes.stream()
                .max(Comparator.comparing(Jogador::calcularPatrimonioLiquido))
                .orElse(null);
    }
}
