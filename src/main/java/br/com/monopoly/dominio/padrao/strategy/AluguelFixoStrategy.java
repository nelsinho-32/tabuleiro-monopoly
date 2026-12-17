package br.com.monopoly.dominio.padrao.strategy;

import br.com.monopoly.dominio.modelo.Propriedade;
import br.com.monopoly.dominio.modelo.ResultadoDados;

import java.math.BigDecimal;

public class AluguelFixoStrategy implements EstrategiaCalculoAluguel {

    @Override
    public BigDecimal calcularAluguel(Propriedade propriedade, ResultadoDados ultimoLancamento, int quantidadeEmpresasDono) {
        return propriedade.getAluguelBase();
    }
}
