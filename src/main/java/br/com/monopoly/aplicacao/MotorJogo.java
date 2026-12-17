package br.com.monopoly.aplicacao;

import br.com.monopoly.dominio.modelo.BaralhoSorte;
import br.com.monopoly.dominio.modelo.ConfiguracaoJogo;
import br.com.monopoly.dominio.modelo.Dados;
import br.com.monopoly.dominio.modelo.DadosAleatorios;
import br.com.monopoly.dominio.modelo.EventoJogo;
import br.com.monopoly.dominio.modelo.Jogador;
import br.com.monopoly.dominio.modelo.Partida;
import br.com.monopoly.dominio.modelo.PropostaNegociacao;
import br.com.monopoly.dominio.modelo.Propriedade;
import br.com.monopoly.dominio.modelo.Tabuleiro;
import br.com.monopoly.dominio.modelo.TipoEventoJogo;
import br.com.monopoly.dominio.padrao.command.ComandoJogo;
import br.com.monopoly.dominio.padrao.command.ComprarPropriedadeComando;
import br.com.monopoly.dominio.padrao.command.LancarEMoverComando;
import br.com.monopoly.dominio.padrao.command.MelhorarPropriedadeComando;
import br.com.monopoly.dominio.padrao.command.NegociarComando;
import br.com.monopoly.dominio.padrao.command.PagarFiancaComando;
import br.com.monopoly.dominio.padrao.command.ResultadoComando;
import br.com.monopoly.dominio.padrao.command.VenderPropriedadeBancoComando;
import br.com.monopoly.dominio.padrao.factory.FabricaTabuleiro;
import br.com.monopoly.dominio.padrao.factory.FabricaTabuleiroPadrao;
import br.com.monopoly.dominio.padrao.strategy.EstrategiaCondicaoVitoria;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class MotorJogo {

    private final Map<String, Partida> partidas = new ConcurrentHashMap<>();

    public record EntradaJogador(String nome, String personagem) {
    }

    public Partida criarPartida(
            List<EntradaJogador> entradasJogadores,
            ConfiguracaoJogo configuracao,
            FabricaTabuleiro fabricaTabuleiro,
            Dados dados,
            BaralhoSorte baralho,
            boolean embaralharOrdem
    ) {
        if (entradasJogadores == null || entradasJogadores.size() < 2) {
            throw new IllegalArgumentException("A partida deve possuir no minimo dois jogadores.");
        }

        ConfiguracaoJogo configEfetiva = configuracao != null ? configuracao : ConfiguracaoJogo.construtor().construir();
        Tabuleiro tabuleiro = (fabricaTabuleiro != null ? fabricaTabuleiro : new FabricaTabuleiroPadrao()).criarTabuleiro();
        Dados dadosEfetivos = dados != null ? dados : new DadosAleatorios();
        BaralhoSorte baralhoEfetivo = baralho != null ? baralho : BaralhoSorte.criarPadrao();

        List<Jogador> jogadores = new ArrayList<>();
        for (EntradaJogador entrada : entradasJogadores) {
            if (entrada.nome() == null || entrada.nome().isBlank()) {
                throw new IllegalArgumentException("Nome do jogador e obrigatorio.");
            }
            if (entrada.personagem() == null || entrada.personagem().isBlank()) {
                throw new IllegalArgumentException("Personagem do jogador e obrigatorio.");
            }
            jogadores.add(new Jogador(entrada.nome().trim(), entrada.personagem().trim(), configEfetiva.getSaldoInicial()));
        }

        if (embaralharOrdem) {
            Collections.shuffle(jogadores);
        }

        Partida partida = new Partida(tabuleiro, jogadores, baralhoEfetivo, configEfetiva, dadosEfetivos);
        partida.getPublicadorEventos().publicar(EventoJogo.criar(
                TipoEventoJogo.PARTIDA_INICIADA,
                "Partida iniciada com " + jogadores.size() + " jogadores. Primeiro a jogar: " + partida.getJogadorAtual().getNome(),
                partida.getJogadorAtual().getId()
        ));

        partidas.put(partida.getId(), partida);
        return partida;
    }

    public Partida obterPartida(String partidaId) {
        Partida partida = partidas.get(partidaId);
        if (partida == null) {
            throw new NoSuchElementException("Partida nao encontrada: " + partidaId);
        }
        return partida;
    }

    public ResultadoComando lancarEMover(String partidaId) {
        Partida partida = obterPartida(partidaId);
        return executarComando(new LancarEMoverComando(new ContextoPartida(partida)));
    }

    public ResultadoComando comprarPropriedadePendente(String partidaId) {
        Partida partida = obterPartida(partidaId);
        return executarComando(new ComprarPropriedadeComando(new ContextoPartida(partida)));
    }

    public ResultadoComando melhorarPropriedade(String partidaId, String propriedadeId) {
        Partida partida = obterPartida(partidaId);
        return executarComando(new MelhorarPropriedadeComando(new ContextoPartida(partida), propriedadeId));
    }

    public ResultadoComando venderPropriedadeAoBanco(String partidaId, String propriedadeId) {
        Partida partida = obterPartida(partidaId);
        return executarComando(new VenderPropriedadeBancoComando(new ContextoPartida(partida), propriedadeId));
    }

    public ResultadoComando pagarFianca(String partidaId) {
        Partida partida = obterPartida(partidaId);
        return executarComando(new PagarFiancaComando(new ContextoPartida(partida)));
    }

    public ResultadoComando executarNegociacao(
            String partidaId,
            String proponenteId,
            String destinatarioId,
            List<String> propriedadesOfertadasIds,
            List<String> propriedadesSolicitadasIds,
            BigDecimal dinheiroOfertado,
            BigDecimal dinheiroSolicitado,
            boolean aceitaPeloDestinatario
    ) {
        Partida partida = obterPartida(partidaId);
        Jogador proponente = partida.buscarJogadorPorId(proponenteId)
                .orElseThrow(() -> new NoSuchElementException("Proponente nao encontrado."));
        Jogador destinatario = partida.buscarJogadorPorId(destinatarioId)
                .orElseThrow(() -> new NoSuchElementException("Destinatario nao encontrado."));

        List<Propriedade> ofertadas = resolverPropriedades(partida, propriedadesOfertadasIds);
        List<Propriedade> solicitadas = resolverPropriedades(partida, propriedadesSolicitadasIds);

        PropostaNegociacao proposta = PropostaNegociacao.construtor()
                .proponente(proponente)
                .destinatario(destinatario)
                .propriedadesOfertadas(ofertadas)
                .propriedadesSolicitadas(solicitadas)
                .dinheiroOfertado(dinheiroOfertado)
                .dinheiroSolicitado(dinheiroSolicitado)
                .aceitaPeloDestinatario(aceitaPeloDestinatario)
                .construir();

        return executarComando(new NegociarComando(new ContextoPartida(partida), proposta));
    }

    public Partida encerrarTurno(String partidaId) {
        Partida partida = obterPartida(partidaId);
        if (partida.isEncerrada()) {
            return partida;
        }
        partida.avancarTurno();
        EstrategiaCondicaoVitoria estrategia = partida.getConfiguracao().getEstrategiaVitoria();
        if (estrategia.isPartidaEncerrada(partida)) {
            partida.encerrarPartida(estrategia.determinarVencedor(partida));
        }
        return partida;
    }

    public ResumoPartida obterResumo(String partidaId) {
        Partida partida = obterPartida(partidaId);
        List<Jogador> ordenados = partida.getJogadores().stream()
                .sorted(Comparator
                        .comparing(Jogador::isFalido)
                        .thenComparing(Comparator.comparing(Jogador::calcularPatrimonioLiquido).reversed()))
                .toList();

        List<ClassificacaoJogador> classificacao = new ArrayList<>();
        for (int i = 0; i < ordenados.size(); i++) {
            Jogador j = ordenados.get(i);
            classificacao.add(new ClassificacaoJogador(
                    i + 1,
                    j.getId(),
                    j.getNome(),
                    j.getPersonagem(),
                    j.getSaldo(),
                    j.calcularPatrimonioLiquido(),
                    j.getPropriedades().size(),
                    j.getEstado().getNome()
            ));
        }

        Jogador vencedor = partida.getVencedor();
        return new ResumoPartida(
                partida.getId(),
                partida.isEncerrada(),
                partida.getRodada(),
                vencedor != null ? vencedor.getNome() : null,
                vencedor != null ? vencedor.getPersonagem() : null,
                classificacao
        );
    }

    private List<Propriedade> resolverPropriedades(Partida partida, List<String> propriedadeIds) {
        if (propriedadeIds == null || propriedadeIds.isEmpty()) {
            return List.of();
        }
        List<Propriedade> resultado = new ArrayList<>();
        for (String id : propriedadeIds) {
            Propriedade propriedade = partida.getTabuleiro().buscarPropriedadePorId(id)
                    .orElseThrow(() -> new NoSuchElementException("Propriedade nao encontrada: " + id));
            resultado.add(propriedade);
        }
        return resultado;
    }

    private ResultadoComando executarComando(ComandoJogo comando) {
        ResultadoComando resultado = comando.executar();
        Partida partida = resultado.partida();
        if (!partida.isEncerrada()) {
            EstrategiaCondicaoVitoria estrategia = partida.getConfiguracao().getEstrategiaVitoria();
            if (estrategia.isPartidaEncerrada(partida)) {
                partida.encerrarPartida(estrategia.determinarVencedor(partida));
            }
        }
        return resultado;
    }
}
