package br.com.monopoly.dominio.padrao.factory;

import br.com.monopoly.dominio.modelo.Propriedade;
import br.com.monopoly.dominio.modelo.Tabuleiro;
import br.com.monopoly.dominio.modelo.TipoPropriedade;
import br.com.monopoly.dominio.padrao.strategy.AluguelEmpresaStrategy;
import br.com.monopoly.dominio.padrao.strategy.AluguelMelhoradoStrategy;
import br.com.monopoly.dominio.padrao.strategy.EstrategiaCalculoAluguel;

import java.math.BigDecimal;
import java.util.List;

public class FabricaTabuleiroPadrao implements FabricaTabuleiro {

    @Override
    public Tabuleiro criarTabuleiro() {
        EstrategiaCalculoAluguel aluguelMelhorado = new AluguelMelhoradoStrategy();
        EstrategiaCalculoAluguel aluguelEmpresa = new AluguelEmpresaStrategy();

        List<CasaTabuleiro> casas = List.of(
                new CasaInicio(0, "Ponto de Partida"),
                propriedade(1, "Terreno Vila Nova", TipoPropriedade.TERRENO, "120", "20", "80", 3, aluguelMelhorado),
                new CasaSorteOuReves(2, "Sorte ou Reves"),
                propriedade(3, "Bairro Jardim das Flores", TipoPropriedade.BAIRRO, "180", "30", "100", 3, aluguelMelhorado),
                new CasaImpostos(4, "Imposto Predial", new BigDecimal("120")),
                propriedade(5, "Companhia de Energia", TipoPropriedade.EMPRESA, "220", "15", "0", 0, aluguelEmpresa),
                propriedade(6, "Padaria Central", TipoPropriedade.ESTABELECIMENTO_COMERCIAL, "200", "35", "110", 3, aluguelMelhorado),
                new CasaDescanso(7, "Praca de Descanso"),
                propriedade(8, "Terreno Alto da Colina", TipoPropriedade.TERRENO, "240", "40", "120", 3, aluguelMelhorado),
                new CasaSorteOuReves(9, "Sorte ou Reves"),
                new CasaPrisao(10, "Prisao Estadual"),
                propriedade(11, "Bairro Centro Historico", TipoPropriedade.BAIRRO, "280", "50", "140", 3, aluguelMelhorado),
                propriedade(12, "Companhia de Saneamento", TipoPropriedade.EMPRESA, "240", "18", "0", 0, aluguelEmpresa),
                propriedade(13, "Shopping Avenida", TipoPropriedade.ESTABELECIMENTO_COMERCIAL, "320", "60", "160", 3, aluguelMelhorado),
                new CasaImpostos(14, "Imposto sobre Patrimonio", new BigDecimal("180")),
                new CasaDescanso(15, "Parque Municipal"),
                propriedade(16, "Terreno Beira Mar", TipoPropriedade.TERRENO, "350", "65", "180", 3, aluguelMelhorado),
                new CasaSorteOuReves(17, "Sorte ou Reves"),
                propriedade(18, "Bairro Jardins Nobres", TipoPropriedade.BAIRRO, "400", "80", "200", 3, aluguelMelhorado),
                propriedade(19, "Hotel Metropole", TipoPropriedade.ESTABELECIMENTO_COMERCIAL, "450", "95", "220", 3, aluguelMelhorado)
        );

        return new Tabuleiro(casas);
    }

    private CasaPropriedade propriedade(
            int indice,
            String nome,
            TipoPropriedade tipo,
            String preco,
            String aluguelBase,
            String custoMelhoria,
            int maximoMelhorias,
            EstrategiaCalculoAluguel estrategia
    ) {
        Propriedade prop = new Propriedade(
                nome,
                tipo,
                new BigDecimal(preco),
                new BigDecimal(aluguelBase),
                new BigDecimal(custoMelhoria),
                maximoMelhorias,
                true,
                estrategia
        );
        return new CasaPropriedade(indice, prop);
    }
}
