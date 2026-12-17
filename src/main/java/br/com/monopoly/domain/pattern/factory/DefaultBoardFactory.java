package br.com.monopoly.domain.pattern.factory;

import br.com.monopoly.domain.model.Board;
import br.com.monopoly.domain.model.Property;
import br.com.monopoly.domain.model.PropertyType;
import br.com.monopoly.domain.pattern.strategy.CompanyRentStrategy;
import br.com.monopoly.domain.pattern.strategy.RentCalculationStrategy;
import br.com.monopoly.domain.pattern.strategy.UpgradedRentStrategy;

import java.math.BigDecimal;
import java.util.List;

public class DefaultBoardFactory implements BoardFactory {

    @Override
    public Board createBoard() {
        RentCalculationStrategy upgradedRent = new UpgradedRentStrategy();
        RentCalculationStrategy companyRent = new CompanyRentStrategy();

        List<BoardSpace> spaces = List.of(
                new StartSpace(0, "Ponto de Partida"),
                property(1, "Terreno Vila Nova", PropertyType.TERRENO, "120", "20", "80", 3, upgradedRent),
                new LuckOrSetbackSpace(2, "Sorte ou Reves"),
                property(3, "Bairro Jardim das Flores", PropertyType.BAIRRO, "180", "30", "100", 3, upgradedRent),
                new TaxSpace(4, "Imposto Predial", new BigDecimal("120")),
                property(5, "Companhia de Energia", PropertyType.EMPRESA, "220", "15", "0", 0, companyRent),
                property(6, "Padaria Central", PropertyType.ESTABELECIMENTO_COMERCIAL, "200", "35", "110", 3, upgradedRent),
                new RestSpace(7, "Praca de Descanso"),
                property(8, "Terreno Alto da Colina", PropertyType.TERRENO, "240", "40", "120", 3, upgradedRent),
                new LuckOrSetbackSpace(9, "Sorte ou Reves"),
                new PrisonSpace(10, "Prisao Estadual"),
                property(11, "Bairro Centro Historico", PropertyType.BAIRRO, "280", "50", "140", 3, upgradedRent),
                property(12, "Companhia de Saneamento", PropertyType.EMPRESA, "240", "18", "0", 0, companyRent),
                property(13, "Shopping Avenida", PropertyType.ESTABELECIMENTO_COMERCIAL, "320", "60", "160", 3, upgradedRent),
                new TaxSpace(14, "Imposto sobre Patrimonio", new BigDecimal("180")),
                new RestSpace(15, "Parque Municipal"),
                property(16, "Terreno Beira Mar", PropertyType.TERRENO, "350", "65", "180", 3, upgradedRent),
                new LuckOrSetbackSpace(17, "Sorte ou Reves"),
                property(18, "Bairro Jardins Nobres", PropertyType.BAIRRO, "400", "80", "200", 3, upgradedRent),
                property(19, "Hotel Metropole", PropertyType.ESTABELECIMENTO_COMERCIAL, "450", "95", "220", 3, upgradedRent)
        );

        return new Board(spaces);
    }

    private PropertySpace property(
            int index,
            String name,
            PropertyType type,
            String price,
            String baseRent,
            String upgradeCost,
            int maxUpgrades,
            RentCalculationStrategy strategy
    ) {
        Property prop = new Property(
                name,
                type,
                new BigDecimal(price),
                new BigDecimal(baseRent),
                new BigDecimal(upgradeCost),
                maxUpgrades,
                true,
                strategy
        );
        return new PropertySpace(index, prop);
    }
}
