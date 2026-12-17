package br.com.monopoly.apresentacao.rest;

import br.com.monopoly.aplicacao.MotorJogo;
import br.com.monopoly.aplicacao.ResumoPartida;
import br.com.monopoly.apresentacao.rest.dto.CriarPartidaRequisicao;
import br.com.monopoly.apresentacao.rest.dto.EstadoPartidaResposta;
import br.com.monopoly.apresentacao.rest.dto.NegociacaoRequisicao;
import br.com.monopoly.dominio.modelo.BaralhoSorte;
import br.com.monopoly.dominio.modelo.ConfiguracaoJogo;
import br.com.monopoly.dominio.modelo.DadosAleatorios;
import br.com.monopoly.dominio.modelo.Partida;
import br.com.monopoly.dominio.padrao.command.ResultadoComando;
import br.com.monopoly.dominio.padrao.factory.FabricaTabuleiroPadrao;
import br.com.monopoly.dominio.padrao.strategy.LimiteRodadasPatrimonioStrategy;
import br.com.monopoly.dominio.padrao.strategy.UltimoSolventeStrategy;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/partidas")
public class ControladorJogo {

    private final MotorJogo motorJogo;

    public ControladorJogo(MotorJogo motorJogo) {
        this.motorJogo = motorJogo;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EstadoPartidaResposta criarPartida(@RequestBody CriarPartidaRequisicao requisicao) {
        if (requisicao == null || requisicao.jogadores() == null) {
            throw new IllegalArgumentException("Lista de jogadores e obrigatoria.");
        }

        List<MotorJogo.EntradaJogador> jogadores = requisicao.jogadores().stream()
                .map(j -> new MotorJogo.EntradaJogador(j.nome(), j.personagem()))
                .toList();

        ConfiguracaoJogo.Construtor config = ConfiguracaoJogo.construtor();
        if (requisicao.saldoInicial() != null) {
            config.saldoInicial(requisicao.saldoInicial());
        }
        if (requisicao.recompensaVolta() != null) {
            config.recompensaVolta(requisicao.recompensaVolta());
        }
        if (requisicao.maximoRodadas() != null) {
            config.maximoRodadas(requisicao.maximoRodadas());
        }
        if (Boolean.TRUE.equals(requisicao.usarVitoriaPorRodadas())) {
            config.estrategiaVitoria(new LimiteRodadasPatrimonioStrategy());
        } else {
            config.estrategiaVitoria(new UltimoSolventeStrategy());
        }

        boolean embaralhar = requisicao.embaralharOrdem() == null || requisicao.embaralharOrdem();
        Partida partida = motorJogo.criarPartida(
                jogadores,
                config.construir(),
                new FabricaTabuleiroPadrao(),
                new DadosAleatorios(),
                BaralhoSorte.criarPadrao(),
                embaralhar
        );
        return EstadoPartidaResposta.criar(partida);
    }

    @GetMapping("/{partidaId}")
    public EstadoPartidaResposta obterEstado(@PathVariable String partidaId) {
        return EstadoPartidaResposta.criar(motorJogo.obterPartida(partidaId));
    }

    @PostMapping("/{partidaId}/lancar")
    public RespostaAcao lancarDados(@PathVariable String partidaId) {
        ResultadoComando resultado = motorJogo.lancarEMover(partidaId);
        return new RespostaAcao(resultado.sucesso(), resultado.mensagem(), EstadoPartidaResposta.criar(resultado.partida()));
    }

    @PostMapping("/{partidaId}/comprar")
    public RespostaAcao comprarPropriedade(@PathVariable String partidaId) {
        ResultadoComando resultado = motorJogo.comprarPropriedadePendente(partidaId);
        return new RespostaAcao(resultado.sucesso(), resultado.mensagem(), EstadoPartidaResposta.criar(resultado.partida()));
    }

    @PostMapping("/{partidaId}/propriedades/{propriedadeId}/melhorar")
    public RespostaAcao melhorarPropriedade(@PathVariable String partidaId, @PathVariable String propriedadeId) {
        ResultadoComando resultado = motorJogo.melhorarPropriedade(partidaId, propriedadeId);
        return new RespostaAcao(resultado.sucesso(), resultado.mensagem(), EstadoPartidaResposta.criar(resultado.partida()));
    }

    @PostMapping("/{partidaId}/propriedades/{propriedadeId}/vender")
    public RespostaAcao venderPropriedade(@PathVariable String partidaId, @PathVariable String propriedadeId) {
        ResultadoComando resultado = motorJogo.venderPropriedadeAoBanco(partidaId, propriedadeId);
        return new RespostaAcao(resultado.sucesso(), resultado.mensagem(), EstadoPartidaResposta.criar(resultado.partida()));
    }

    @PostMapping("/{partidaId}/fianca")
    public RespostaAcao pagarFianca(@PathVariable String partidaId) {
        ResultadoComando resultado = motorJogo.pagarFianca(partidaId);
        return new RespostaAcao(resultado.sucesso(), resultado.mensagem(), EstadoPartidaResposta.criar(resultado.partida()));
    }

    @PostMapping("/{partidaId}/negociar")
    public RespostaAcao negociar(@PathVariable String partidaId, @RequestBody NegociacaoRequisicao requisicao) {
        ResultadoComando resultado = motorJogo.executarNegociacao(
                partidaId,
                requisicao.proponenteId(),
                requisicao.destinatarioId(),
                requisicao.propriedadesOfertadasIds(),
                requisicao.propriedadesSolicitadasIds(),
                requisicao.dinheiroOfertado() != null ? requisicao.dinheiroOfertado() : BigDecimal.ZERO,
                requisicao.dinheiroSolicitado() != null ? requisicao.dinheiroSolicitado() : BigDecimal.ZERO,
                requisicao.aceitaPeloDestinatario()
        );
        return new RespostaAcao(resultado.sucesso(), resultado.mensagem(), EstadoPartidaResposta.criar(resultado.partida()));
    }

    @PostMapping("/{partidaId}/encerrar-turno")
    public EstadoPartidaResposta encerrarTurno(@PathVariable String partidaId) {
        return EstadoPartidaResposta.criar(motorJogo.encerrarTurno(partidaId));
    }

    @GetMapping("/{partidaId}/resumo")
    public ResumoPartida obterResumo(@PathVariable String partidaId) {
        return motorJogo.obterResumo(partidaId);
    }

    @GetMapping("/saude")
    public Map<String, String> saude() {
        return Map.of("status", "ATIVO");
    }

    public record RespostaAcao(boolean sucesso, String mensagem, EstadoPartidaResposta estado) {
    }
}
