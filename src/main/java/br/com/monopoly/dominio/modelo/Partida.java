package br.com.monopoly.dominio.modelo;

import br.com.monopoly.dominio.padrao.observer.HistoricoEventosMemoria;
import br.com.monopoly.dominio.padrao.observer.PublicadorEventosJogo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class Partida {

    private final String id;
    private final Tabuleiro tabuleiro;
    private final List<Jogador> jogadores;
    private final BaralhoSorte baralho;
    private final ConfiguracaoJogo configuracao;
    private final Dados dados;
    private final PublicadorEventosJogo publicadorEventos;
    private final HistoricoEventosMemoria historicoEventos;

    private int indiceJogadorAtual;
    private int rodada;
    private boolean encerrada;
    private Jogador vencedor;
    private ResultadoDados ultimoLancamento;
    private Propriedade propriedadePendenteCompra;
    private boolean dadosLancadosNoTurno;

    public Partida(
            Tabuleiro tabuleiro,
            List<Jogador> jogadores,
            BaralhoSorte baralho,
            ConfiguracaoJogo configuracao,
            Dados dados
    ) {
        if (jogadores == null || jogadores.size() < 2) {
            throw new IllegalArgumentException("A partida exige no minimo 2 jogadores.");
        }
        this.id = UUID.randomUUID().toString();
        this.tabuleiro = tabuleiro;
        this.jogadores = new ArrayList<>(jogadores);
        this.baralho = baralho;
        this.configuracao = configuracao;
        this.dados = dados;
        this.publicadorEventos = new PublicadorEventosJogo();
        this.historicoEventos = new HistoricoEventosMemoria();
        this.publicadorEventos.inscrever(this.historicoEventos);
        this.indiceJogadorAtual = 0;
        this.rodada = 1;
        this.encerrada = false;
        this.dadosLancadosNoTurno = false;
    }

    public Jogador getJogadorAtual() {
        return jogadores.get(indiceJogadorAtual);
    }

    public List<Jogador> getJogadoresSolventes() {
        return jogadores.stream()
                .filter(j -> !j.isFalido())
                .toList();
    }

    public Optional<Jogador> buscarJogadorPorId(String jogadorId) {
        return jogadores.stream()
                .filter(j -> j.getId().equals(jogadorId))
                .findFirst();
    }

    public void avancarTurno() {
        if (encerrada) {
            return;
        }
        this.propriedadePendenteCompra = null;
        this.dadosLancadosNoTurno = false;

        int tentativas = 0;
        do {
            indiceJogadorAtual = (indiceJogadorAtual + 1) % jogadores.size();
            if (indiceJogadorAtual == 0) {
                rodada++;
            }
            tentativas++;
        } while (getJogadorAtual().isFalido() && tentativas <= jogadores.size());
    }

    public void encerrarPartida(Jogador vencedor) {
        this.encerrada = true;
        this.vencedor = vencedor;
        this.propriedadePendenteCompra = null;
        String nomeVencedor = vencedor != null ? vencedor.getNome() : "Sem vencedor";
        publicadorEventos.publicar(EventoJogo.criar(
                TipoEventoJogo.PARTIDA_ENCERRADA,
                "Partida encerrada! Vencedor: " + nomeVencedor,
                vencedor != null ? vencedor.getId() : null
        ));
    }

    public String getId() {
        return id;
    }

    public Tabuleiro getTabuleiro() {
        return tabuleiro;
    }

    public List<Jogador> getJogadores() {
        return Collections.unmodifiableList(jogadores);
    }

    public BaralhoSorte getBaralho() {
        return baralho;
    }

    public ConfiguracaoJogo getConfiguracao() {
        return configuracao;
    }

    public Dados getDados() {
        return dados;
    }

    public PublicadorEventosJogo getPublicadorEventos() {
        return publicadorEventos;
    }

    public List<EventoJogo> getHistoricoEventos() {
        return historicoEventos.getEventos();
    }

    public int getIndiceJogadorAtual() {
        return indiceJogadorAtual;
    }

    public int getRodada() {
        return rodada;
    }

    public boolean isEncerrada() {
        return encerrada;
    }

    public Jogador getVencedor() {
        return vencedor;
    }

    public ResultadoDados getUltimoLancamento() {
        return ultimoLancamento;
    }

    public void setUltimoLancamento(ResultadoDados ultimoLancamento) {
        this.ultimoLancamento = ultimoLancamento;
    }

    public Propriedade getPropriedadePendenteCompra() {
        return propriedadePendenteCompra;
    }

    public void setPropriedadePendenteCompra(Propriedade propriedadePendenteCompra) {
        this.propriedadePendenteCompra = propriedadePendenteCompra;
    }

    public boolean isDadosLancadosNoTurno() {
        return dadosLancadosNoTurno;
    }

    public void setDadosLancadosNoTurno(boolean dadosLancadosNoTurno) {
        this.dadosLancadosNoTurno = dadosLancadosNoTurno;
    }
}
