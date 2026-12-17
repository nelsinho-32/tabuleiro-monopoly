package br.com.monopoly.dominio.padrao.strategy;

import br.com.monopoly.dominio.modelo.Propriedade;
import br.com.monopoly.dominio.modelo.ResultadoDados;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class AluguelMelhoradoStrategy implements EstrategiaCalculoAluguel {

    private static final BigDecimal MULTIPLICADOR_MELHORIA = new BigDecimal("0.75");

    @Override
    public BigDecimal calcularAluguel(Propriedade propriedade, ResultadoDados ultimoLancamento, int quantidadeEmpresasDono) {
        BigDecimal fator = BigDecimal.ONE.add(
                MULTIPLICADOR_MELHORIA.multiply(BigDecimal.valueOf(propriedade.getNivelMelhoria()))
        );
        return propriedade.getAluguelBase().multiply(fator).setScale(2, RoundingMode.HALF_UP);
    }
}
