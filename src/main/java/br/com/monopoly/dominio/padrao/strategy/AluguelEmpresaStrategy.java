package br.com.monopoly.dominio.padrao.strategy;

import br.com.monopoly.dominio.modelo.Propriedade;
import br.com.monopoly.dominio.modelo.ResultadoDados;

import java.math.BigDecimal;

public class AluguelEmpresaStrategy implements EstrategiaCalculoAluguel {

    @Override
    public BigDecimal calcularAluguel(Propriedade propriedade, ResultadoDados ultimoLancamento, int quantidadeEmpresasDono) {
        int somaDados = ultimoLancamento != null ? ultimoLancamento.total() : 7;
        int empresas = Math.max(1, quantidadeEmpresasDono);
        return propriedade.getAluguelBase()
                .multiply(BigDecimal.valueOf(somaDados))
                .multiply(BigDecimal.valueOf(empresas));
    }
}
