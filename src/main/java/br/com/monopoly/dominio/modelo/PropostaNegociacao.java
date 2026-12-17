package br.com.monopoly.dominio.modelo;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PropostaNegociacao {

    private final Jogador proponente;
    private final Jogador destinatario;
    private final List<Propriedade> propriedadesOfertadas;
    private final List<Propriedade> propriedadesSolicitadas;
    private final BigDecimal dinheiroOfertado;
    private final BigDecimal dinheiroSolicitado;
    private final boolean aceitaPeloDestinatario;

    private PropostaNegociacao(Construtor construtor) {
        this.proponente = construtor.proponente;
        this.destinatario = construtor.destinatario;
        this.propriedadesOfertadas = Collections.unmodifiableList(new ArrayList<>(construtor.propriedadesOfertadas));
        this.propriedadesSolicitadas = Collections.unmodifiableList(new ArrayList<>(construtor.propriedadesSolicitadas));
        this.dinheiroOfertado = construtor.dinheiroOfertado;
        this.dinheiroSolicitado = construtor.dinheiroSolicitado;
        this.aceitaPeloDestinatario = construtor.aceitaPeloDestinatario;
    }

    public static Construtor construtor() {
        return new Construtor();
    }

    public Jogador getProponente() {
        return proponente;
    }

    public Jogador getDestinatario() {
        return destinatario;
    }

    public List<Propriedade> getPropriedadesOfertadas() {
        return propriedadesOfertadas;
    }

    public List<Propriedade> getPropriedadesSolicitadas() {
        return propriedadesSolicitadas;
    }

    public BigDecimal getDinheiroOfertado() {
        return dinheiroOfertado;
    }

    public BigDecimal getDinheiroSolicitado() {
        return dinheiroSolicitado;
    }

    public boolean isAceitaPeloDestinatario() {
        return aceitaPeloDestinatario;
    }

    public static class Construtor {
        private Jogador proponente;
        private Jogador destinatario;
        private List<Propriedade> propriedadesOfertadas = new ArrayList<>();
        private List<Propriedade> propriedadesSolicitadas = new ArrayList<>();
        private BigDecimal dinheiroOfertado = BigDecimal.ZERO;
        private BigDecimal dinheiroSolicitado = BigDecimal.ZERO;
        private boolean aceitaPeloDestinatario = false;

        public Construtor proponente(Jogador proponente) {
            this.proponente = proponente;
            return this;
        }

        public Construtor destinatario(Jogador destinatario) {
            this.destinatario = destinatario;
            return this;
        }

        public Construtor propriedadesOfertadas(List<Propriedade> propriedadesOfertadas) {
            this.propriedadesOfertadas = propriedadesOfertadas != null ? propriedadesOfertadas : new ArrayList<>();
            return this;
        }

        public Construtor propriedadesSolicitadas(List<Propriedade> propriedadesSolicitadas) {
            this.propriedadesSolicitadas = propriedadesSolicitadas != null ? propriedadesSolicitadas : new ArrayList<>();
            return this;
        }

        public Construtor dinheiroOfertado(BigDecimal dinheiroOfertado) {
            this.dinheiroOfertado = dinheiroOfertado != null ? dinheiroOfertado : BigDecimal.ZERO;
            return this;
        }

        public Construtor dinheiroSolicitado(BigDecimal dinheiroSolicitado) {
            this.dinheiroSolicitado = dinheiroSolicitado != null ? dinheiroSolicitado : BigDecimal.ZERO;
            return this;
        }

        public Construtor aceitaPeloDestinatario(boolean aceitaPeloDestinatario) {
            this.aceitaPeloDestinatario = aceitaPeloDestinatario;
            return this;
        }

        public PropostaNegociacao construir() {
            return new PropostaNegociacao(this);
        }
    }
}
