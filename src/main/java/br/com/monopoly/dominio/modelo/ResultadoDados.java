package br.com.monopoly.dominio.modelo;

public record ResultadoDados(int dado1, int dado2) {

    public int total() {
        return dado1 + dado2;
    }

    public boolean isDuplo() {
        return dado1 == dado2;
    }
}
