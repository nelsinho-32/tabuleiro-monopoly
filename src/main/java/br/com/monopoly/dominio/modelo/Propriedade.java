package br.com.monopoly.dominio.modelo;

import br.com.monopoly.dominio.padrao.strategy.EstrategiaCalculoAluguel;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

public class Propriedade {

    private final String id;
    private final String nome;
    private final TipoPropriedade tipo;
    private final BigDecimal precoCompra;
    private final BigDecimal aluguelBase;
    private final BigDecimal custoMelhoria;
    private final int maximoMelhorias;
    private final boolean compravel;
    private final EstrategiaCalculoAluguel estrategiaAluguel;
    private Jogador proprietario;
    private int nivelMelhoria;

    public Propriedade(
            String nome,
            TipoPropriedade tipo,
            BigDecimal precoCompra,
            BigDecimal aluguelBase,
            BigDecimal custoMelhoria,
            int maximoMelhorias,
            boolean compravel,
            EstrategiaCalculoAluguel estrategiaAluguel
    ) {
        this.id = UUID.randomUUID().toString();
        this.nome = nome;
        this.tipo = tipo;
        this.precoCompra = precoCompra;
        this.aluguelBase = aluguelBase;
        this.custoMelhoria = custoMelhoria;
        this.maximoMelhorias = maximoMelhorias;
        this.compravel = compravel;
        this.estrategiaAluguel = estrategiaAluguel;
        this.nivelMelhoria = 0;
    }

    public BigDecimal calcularAluguel(ResultadoDados ultimoLancamento, int quantidadeEmpresasDono) {
        return estrategiaAluguel.calcularAluguel(this, ultimoLancamento, quantidadeEmpresasDono);
    }

    public boolean podeMelhorar() {
        return tipo.isMelhoravel() && proprietario != null && nivelMelhoria < maximoMelhorias;
    }

    public void melhorar() {
        if (!podeMelhorar()) {
            throw new IllegalStateException("Propriedade nao pode ser melhorada.");
        }
        this.nivelMelhoria++;
    }

    public BigDecimal obterValorLiquidacao() {
        BigDecimal vendaBase = precoCompra.multiply(new BigDecimal("0.50"));
        BigDecimal vendaMelhorias = custoMelhoria
                .multiply(BigDecimal.valueOf(nivelMelhoria))
                .multiply(new BigDecimal("0.50"));
        return vendaBase.add(vendaMelhorias).setScale(2, RoundingMode.HALF_UP);
    }

    public void devolverParaBanco() {
        this.proprietario = null;
        this.nivelMelhoria = 0;
    }

    public String getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public TipoPropriedade getTipo() {
        return tipo;
    }

    public BigDecimal getPrecoCompra() {
        return precoCompra;
    }

    public BigDecimal getAluguelBase() {
        return aluguelBase;
    }

    public BigDecimal getCustoMelhoria() {
        return custoMelhoria;
    }

    public int getMaximoMelhorias() {
        return maximoMelhorias;
    }

    public boolean isCompravel() {
        return compravel;
    }

    public boolean isMelhoravel() {
        return tipo.isMelhoravel();
    }

    public Jogador getProprietario() {
        return proprietario;
    }

    public void setProprietario(Jogador proprietario) {
        this.proprietario = proprietario;
    }

    public int getNivelMelhoria() {
        return nivelMelhoria;
    }
}
