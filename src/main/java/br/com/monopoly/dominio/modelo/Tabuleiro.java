package br.com.monopoly.dominio.modelo;

import br.com.monopoly.dominio.padrao.factory.CasaPropriedade;
import br.com.monopoly.dominio.padrao.factory.CasaTabuleiro;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class Tabuleiro {

    private final List<CasaTabuleiro> casas;

    public Tabuleiro(List<CasaTabuleiro> casas) {
        if (casas == null || casas.isEmpty()) {
            throw new IllegalArgumentException("Tabuleiro deve possuir pelo menos uma casa.");
        }
        this.casas = Collections.unmodifiableList(new ArrayList<>(casas));
    }

    public CasaTabuleiro obterCasa(int indice) {
        return casas.get(indice);
    }

    public int tamanho() {
        return casas.size();
    }

    public List<CasaTabuleiro> getCasas() {
        return casas;
    }

    public ResultadoMovimento calcularMovimento(int posicaoAtual, int passos) {
        int posicaoBruta = posicaoAtual + passos;
        boolean completouVolta = posicaoBruta >= casas.size();
        int novaPosicao = posicaoBruta % casas.size();
        return new ResultadoMovimento(novaPosicao, completouVolta);
    }

    public Optional<Propriedade> buscarPropriedadePorId(String propriedadeId) {
        return casas.stream()
                .filter(CasaPropriedade.class::isInstance)
                .map(CasaPropriedade.class::cast)
                .map(CasaPropriedade::getPropriedade)
                .filter(p -> p.getId().equals(propriedadeId))
                .findFirst();
    }

    public int encontrarIndicePrisao() {
        return casas.stream()
                .filter(c -> "PRISAO".equals(c.getTipoCasa()))
                .mapToInt(CasaTabuleiro::getIndice)
                .findFirst()
                .orElse(0);
    }

    public record ResultadoMovimento(int novaPosicao, boolean completouVolta) {
    }
}
