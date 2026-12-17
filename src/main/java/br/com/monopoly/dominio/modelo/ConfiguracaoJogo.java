package br.com.monopoly.dominio.modelo;

import br.com.monopoly.dominio.padrao.strategy.EstrategiaCondicaoVitoria;
import br.com.monopoly.dominio.padrao.strategy.UltimoSolventeStrategy;

import java.math.BigDecimal;

public class ConfiguracaoJogo {

    private final BigDecimal saldoInicial;
    private final BigDecimal recompensaVolta;
    private final BigDecimal valorFianca;
    private final int maximoTurnosPrisao;
    private final int maximoRodadas;
    private final EstrategiaCondicaoVitoria estrategiaVitoria;

    private ConfiguracaoJogo(Construtor construtor) {
        this.saldoInicial = construtor.saldoInicial;
        this.recompensaVolta = construtor.recompensaVolta;
        this.valorFianca = construtor.valorFianca;
        this.maximoTurnosPrisao = construtor.maximoTurnosPrisao;
        this.maximoRodadas = construtor.maximoRodadas;
        this.estrategiaVitoria = construtor.estrategiaVitoria;
    }

    public static Construtor construtor() {
        return new Construtor();
    }

    public BigDecimal getSaldoInicial() {
        return saldoInicial;
    }

    public BigDecimal getRecompensaVolta() {
        return recompensaVolta;
    }

    public BigDecimal getValorFianca() {
        return valorFianca;
    }

    public int getMaximoTurnosPrisao() {
        return maximoTurnosPrisao;
    }

    public int getMaximoRodadas() {
        return maximoRodadas;
    }

    public EstrategiaCondicaoVitoria getEstrategiaVitoria() {
        return estrategiaVitoria;
    }

    public static class Construtor {
        private BigDecimal saldoInicial = new BigDecimal("1500");
        private BigDecimal recompensaVolta = new BigDecimal("200");
        private BigDecimal valorFianca = new BigDecimal("100");
        private int maximoTurnosPrisao = 2;
        private int maximoRodadas = 30;
        private EstrategiaCondicaoVitoria estrategiaVitoria = new UltimoSolventeStrategy();

        public Construtor saldoInicial(BigDecimal saldoInicial) {
            this.saldoInicial = saldoInicial;
            return this;
        }

        public Construtor recompensaVolta(BigDecimal recompensaVolta) {
            this.recompensaVolta = recompensaVolta;
            return this;
        }

        public Construtor valorFianca(BigDecimal valorFianca) {
            this.valorFianca = valorFianca;
            return this;
        }

        public Construtor maximoTurnosPrisao(int maximoTurnosPrisao) {
            this.maximoTurnosPrisao = maximoTurnosPrisao;
            return this;
        }

        public Construtor maximoRodadas(int maximoRodadas) {
            this.maximoRodadas = maximoRodadas;
            return this;
        }

        public Construtor estrategiaVitoria(EstrategiaCondicaoVitoria estrategiaVitoria) {
            this.estrategiaVitoria = estrategiaVitoria;
            return this;
        }

        public ConfiguracaoJogo construir() {
            return new ConfiguracaoJogo(this);
        }
    }
}
