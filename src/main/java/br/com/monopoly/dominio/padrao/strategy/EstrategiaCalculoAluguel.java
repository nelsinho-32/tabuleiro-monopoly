package br.com.monopoly.dominio.padrao.strategy;

import br.com.monopoly.dominio.modelo.Propriedade;
import br.com.monopoly.dominio.modelo.ResultadoDados;

import java.math.BigDecimal;

public interface EstrategiaCalculoAluguel {
    BigDecimal calcularAluguel(Propriedade propriedade, ResultadoDados ultimoLancamento, int quantidadeEmpresasDono);
}
