package br.com.monopoly.dominio.modelo;

import br.com.monopoly.dominio.padrao.state.EstadoAtivo;
import br.com.monopoly.dominio.padrao.state.EstadoFalido;
import br.com.monopoly.dominio.padrao.state.EstadoJogador;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class Jogador {

    private final String id;
    private final String nome;
    private final String personagem;
    private BigDecimal saldo;
    private int posicao;
    private final List<Propriedade> propriedades;
    private EstadoJogador estado;
    private int turnosPrisao;

    public Jogador(String nome, String personagem, BigDecimal saldoInicial) {
        this.id = UUID.randomUUID().toString();
        this.nome = nome;
        this.personagem = personagem;
        this.saldo = saldoInicial;
        this.posicao = 0;
        this.propriedades = new ArrayList<>();
        this.estado = new EstadoAtivo();
        this.turnosPrisao = 0;
    }

    public boolean podePagar(BigDecimal valor) {
        return saldo.compareTo(valor) >= 0;
    }

    public void creditar(BigDecimal valor) {
        if (valor.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Valor de credito nao pode ser negativo.");
        }
        this.saldo = this.saldo.add(valor);
    }

    public void debitar(BigDecimal valor) {
        if (valor.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Valor de debito nao pode ser negativo.");
        }
        if (!podePagar(valor)) {
            throw new IllegalStateException("Saldo insuficiente para " + nome);
        }
        this.saldo = this.saldo.subtract(valor);
    }

    public void adicionarPropriedade(Propriedade propriedade) {
        if (!propriedades.contains(propriedade)) {
            propriedades.add(propriedade);
        }
        propriedade.setProprietario(this);
    }

    public void removerPropriedade(Propriedade propriedade) {
        propriedades.remove(propriedade);
        if (propriedade.getProprietario() == this) {
            propriedade.setProprietario(null);
        }
    }

    public int contarEmpresas() {
        return (int) propriedades.stream()
                .filter(p -> p.getTipo() == TipoPropriedade.EMPRESA)
                .count();
    }

    public BigDecimal obterValorTotalLiquidacao() {
        return propriedades.stream()
                .map(Propriedade::obterValorLiquidacao)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal calcularPatrimonioLiquido() {
        BigDecimal valorPropriedades = propriedades.stream()
                .map(p -> p.getPrecoCompra().add(
                        p.getCustoMelhoria().multiply(BigDecimal.valueOf(p.getNivelMelhoria()))
                ))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return saldo.add(valorPropriedades);
    }

    public void declararFalencia() {
        for (Propriedade propriedade : new ArrayList<>(propriedades)) {
            propriedade.devolverParaBanco();
        }
        propriedades.clear();
        this.saldo = BigDecimal.ZERO;
        this.estado = new EstadoFalido();
    }

    public boolean isFalido() {
        return !estado.isSolvente();
    }

    public void incrementarTurnosPrisao() {
        this.turnosPrisao++;
    }

    public void zerarTurnosPrisao() {
        this.turnosPrisao = 0;
    }

    public String getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getPersonagem() {
        return personagem;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public int getPosicao() {
        return posicao;
    }

    public void setPosicao(int posicao) {
        this.posicao = posicao;
    }

    public List<Propriedade> getPropriedades() {
        return Collections.unmodifiableList(propriedades);
    }

    public EstadoJogador getEstado() {
        return estado;
    }

    public void setEstado(EstadoJogador estado) {
        this.estado = estado;
    }

    public int getTurnosPrisao() {
        return turnosPrisao;
    }
}
