package br.com.monopoly.dominio.modelo;

import java.util.concurrent.ThreadLocalRandom;

public class DadosAleatorios implements Dados {

    @Override
    public ResultadoDados lancar() {
        int dado1 = ThreadLocalRandom.current().nextInt(1, 7);
        int dado2 = ThreadLocalRandom.current().nextInt(1, 7);
        return new ResultadoDados(dado1, dado2);
    }
}
