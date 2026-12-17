package br.com.monopoly.aplicacao;

import br.com.monopoly.dominio.modelo.BaralhoSorte;
import br.com.monopoly.dominio.modelo.CartaSorte;
import br.com.monopoly.dominio.modelo.ConfiguracaoJogo;
import br.com.monopoly.dominio.modelo.Dados;
import br.com.monopoly.dominio.modelo.Jogador;
import br.com.monopoly.dominio.modelo.Partida;
import br.com.monopoly.dominio.modelo.Propriedade;
import br.com.monopoly.dominio.modelo.ResultadoDados;
import br.com.monopoly.dominio.modelo.Tabuleiro;
import br.com.monopoly.dominio.modelo.TipoEventoJogo;
import br.com.monopoly.dominio.modelo.TipoPropriedade;
import br.com.monopoly.dominio.padrao.command.ResultadoComando;
import br.com.monopoly.dominio.padrao.factory.CasaDescanso;
import br.com.monopoly.dominio.padrao.factory.CasaImpostos;
import br.com.monopoly.dominio.padrao.factory.CasaInicio;
import br.com.monopoly.dominio.padrao.factory.CasaPrisao;
import br.com.monopoly.dominio.padrao.factory.CasaPropriedade;
import br.com.monopoly.dominio.padrao.factory.CasaSorteOuReves;
import br.com.monopoly.dominio.padrao.factory.FabricaTabuleiro;
import br.com.monopoly.dominio.padrao.state.EstadoAtivo;
import br.com.monopoly.dominio.padrao.state.EstadoFalido;
import br.com.monopoly.dominio.padrao.state.EstadoPreso;
import br.com.monopoly.dominio.padrao.strategy.AluguelEmpresaStrategy;
import br.com.monopoly.dominio.padrao.strategy.AluguelMelhoradoStrategy;
import br.com.monopoly.dominio.padrao.strategy.LimiteRodadasPatrimonioStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Queue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MotorJogoTest {

    private MotorJogo motor;

    @BeforeEach
    void configurar() {
        motor = new MotorJogo();
    }

    @Test
    void deveExigirNoMinimoDoisJogadores() {
        List<MotorJogo.EntradaJogador> umJogador = List.of(new MotorJogo.EntradaJogador("Ana", "Cartola"));
        assertThrows(IllegalArgumentException.class, () ->
                motor.criarPartida(umJogador, null, null, null, null, false)
        );
    }

    @Test
    void deveInicializarJogadoresNaCasaInicialComSaldoInicial() {
        ConfiguracaoJogo config = ConfiguracaoJogo.construtor()
                .saldoInicial(new BigDecimal("1500"))
                .construir();
        Partida partida = motor.criarPartida(
                doisJogadores(),
                config,
                null,
                dadosFixos(new ResultadoDados(1, 2)),
                null,
                false
        );

        assertEquals(2, partida.getJogadores().size());
        assertEquals(0, partida.getJogadores().get(0).getPosicao());
        assertEquals(0, partida.getJogadores().get(1).getPosicao());
        assertEquals(new BigDecimal("1500"), partida.getJogadores().get(0).getSaldo());
        assertEquals("Ana", partida.getJogadorAtual().getNome());
    }

    @Test
    void deveConcederRecompensaAoCompletarVoltaNoTabuleiro() {
        FabricaTabuleiro tabuleiroCurto = () -> new Tabuleiro(List.of(
                new CasaInicio(0, "Inicio"),
                new CasaDescanso(1, "Descanso 1"),
                new CasaDescanso(2, "Descanso 2"),
                new CasaDescanso(3, "Descanso 3")
        ));
        ConfiguracaoJogo config = ConfiguracaoJogo.construtor()
                .saldoInicial(new BigDecimal("1000"))
                .recompensaVolta(new BigDecimal("200"))
                .construir();
        Partida partida = motor.criarPartida(
                doisJogadores(),
                config,
                tabuleiroCurto,
                dadosFixos(new ResultadoDados(2, 3)),
                null,
                false
        );

        motor.lancarEMover(partida.getId());

        Jogador ana = partida.getJogadores().get(0);
        assertEquals(1, ana.getPosicao());
        assertEquals(new BigDecimal("1200"), ana.getSaldo());
    }

    @Test
    void deveComprarMelhorarECobrarAluguelDePropriedade() {
        Propriedade terreno = new Propriedade(
                "Terreno Central",
                TipoPropriedade.TERRENO,
                new BigDecimal("200"),
                new BigDecimal("100"),
                new BigDecimal("100"),
                3,
                true,
                new AluguelMelhoradoStrategy()
        );
        FabricaTabuleiro fabrica = () -> new Tabuleiro(List.of(
                new CasaInicio(0, "Inicio"),
                new CasaPropriedade(1, terreno),
                new CasaDescanso(2, "Descanso")
        ));
        Partida partida = motor.criarPartida(
                doisJogadores(),
                ConfiguracaoJogo.construtor().saldoInicial(new BigDecimal("1000")).construir(),
                fabrica,
                dadosFixos(new ResultadoDados(1, 0), new ResultadoDados(1, 0)),
                null,
                false
        );

        motor.lancarEMover(partida.getId());
        ResultadoComando compra = motor.comprarPropriedadePendente(partida.getId());
        assertTrue(compra.sucesso());

        ResultadoComando melhoria = motor.melhorarPropriedade(partida.getId(), terreno.getId());
        assertTrue(melhoria.sucesso());
        assertEquals(1, terreno.getNivelMelhoria());

        Jogador ana = partida.getJogadores().get(0);
        assertEquals(new BigDecimal("700"), ana.getSaldo());

        motor.encerrarTurno(partida.getId());
        motor.lancarEMover(partida.getId());

        Jogador bruno = partida.getJogadores().get(1);
        assertEquals(new BigDecimal("825.00"), bruno.getSaldo());
        assertEquals(new BigDecimal("875.00"), ana.getSaldo());
    }

    @Test
    void deveCalcularAluguelDeEmpresaComBaseNosDadosEQuantidadeDeEmpresas() {
        Propriedade comp1 = new Propriedade(
                "Energia",
                TipoPropriedade.EMPRESA,
                new BigDecimal("200"),
                new BigDecimal("10"),
                BigDecimal.ZERO,
                0,
                true,
                new AluguelEmpresaStrategy()
        );
        Propriedade comp2 = new Propriedade(
                "Agua",
                TipoPropriedade.EMPRESA,
                new BigDecimal("200"),
                new BigDecimal("10"),
                BigDecimal.ZERO,
                0,
                true,
                new AluguelEmpresaStrategy()
        );
        FabricaTabuleiro fabrica = () -> new Tabuleiro(List.of(
                new CasaInicio(0, "Inicio"),
                new CasaPropriedade(1, comp1),
                new CasaPropriedade(2, comp2),
                new CasaDescanso(3, "Descanso")
        ));
        Partida partida = motor.criarPartida(
                doisJogadores(),
                ConfiguracaoJogo.construtor().saldoInicial(new BigDecimal("1000")).construir(),
                fabrica,
                dadosFixos(new ResultadoDados(1, 1)),
                null,
                false
        );

        Jogador ana = partida.getJogadores().get(0);
        ana.adicionarPropriedade(comp1);
        ana.adicionarPropriedade(comp2);

        motor.encerrarTurno(partida.getId());
        motor.lancarEMover(partida.getId());

        Jogador bruno = partida.getJogadores().get(1);
        assertEquals(new BigDecimal("960"), bruno.getSaldo());
    }

    @Test
    void deveAplicarCasasEspeciaisImpostosDescansoESorte() {
        BaralhoSorte baralho = new BaralhoSorte(List.of(
                new CartaSorte("Bonus", (ctx, j) -> ctx.recompensarJogador(j, new BigDecimal("50"), TipoEventoJogo.CARTA_SORTE_RETIRADA, "Bonus"))
        ));
        FabricaTabuleiro fabrica = () -> new Tabuleiro(List.of(
                new CasaInicio(0, "Inicio"),
                new CasaImpostos(1, "Imposto", new BigDecimal("100")),
                new CasaSorteOuReves(2, "Sorte"),
                new CasaDescanso(3, "Descanso"),
                new CasaPrisao(4, "Prisao")
        ));
        Partida partida = motor.criarPartida(
                doisJogadores(),
                ConfiguracaoJogo.construtor().saldoInicial(new BigDecimal("500")).valorFianca(new BigDecimal("100")).construir(),
                fabrica,
                dadosFixos(new ResultadoDados(1, 0), new ResultadoDados(1, 2), new ResultadoDados(1, 0)),
                baralho,
                false
        );

        motor.lancarEMover(partida.getId());
        assertEquals(new BigDecimal("400"), partida.getJogadores().get(0).getSaldo());
        motor.encerrarTurno(partida.getId());

        motor.lancarEMover(partida.getId());
        assertEquals(new BigDecimal("500"), partida.getJogadores().get(1).getSaldo());
        motor.encerrarTurno(partida.getId());

        motor.lancarEMover(partida.getId());
        assertEquals(new BigDecimal("450"), partida.getJogadores().get(0).getSaldo());
    }

    @Test
    void deveEnviarParaPrisaoELiberarAoPagarFianca() {
        FabricaTabuleiro fabrica = () -> new Tabuleiro(List.of(
                new CasaInicio(0, "Inicio"),
                new CasaPrisao(1, "Prisao"),
                new CasaDescanso(2, "Descanso")
        ));
        Partida partida = motor.criarPartida(
                doisJogadores(),
                ConfiguracaoJogo.construtor().saldoInicial(new BigDecimal("500")).valorFianca(new BigDecimal("100")).construir(),
                fabrica,
                dadosFixos(new ResultadoDados(1, 0), new ResultadoDados(1, 1)),
                null,
                false
        );

        motor.lancarEMover(partida.getId());
        Jogador ana = partida.getJogadores().get(0);
        assertInstanceOf(EstadoPreso.class, ana.getEstado());

        motor.encerrarTurno(partida.getId());
        motor.lancarEMover(partida.getId());
        motor.encerrarTurno(partida.getId());

        ResultadoComando fianca = motor.pagarFianca(partida.getId());
        assertTrue(fianca.sucesso());
        assertInstanceOf(EstadoAtivo.class, ana.getEstado());
        assertEquals(new BigDecimal("400"), ana.getSaldo());
    }

    @Test
    void deveExecutarNegociacaoComAceiteERecusarSemAceite() {
        Propriedade propA = new Propriedade("Casa A", TipoPropriedade.TERRENO, new BigDecimal("100"), new BigDecimal("20"), new BigDecimal("50"), 2, true, new AluguelMelhoradoStrategy());
        Propriedade propB = new Propriedade("Casa B", TipoPropriedade.BAIRRO, new BigDecimal("150"), new BigDecimal("30"), new BigDecimal("60"), 2, true, new AluguelMelhoradoStrategy());
        FabricaTabuleiro fabrica = () -> new Tabuleiro(List.of(
                new CasaInicio(0, "Inicio"),
                new CasaPropriedade(1, propA),
                new CasaPropriedade(2, propB)
        ));
        Partida partida = motor.criarPartida(
                doisJogadores(),
                ConfiguracaoJogo.construtor().saldoInicial(new BigDecimal("500")).construir(),
                fabrica,
                dadosFixos(new ResultadoDados(1, 1)),
                null,
                false
        );

        Jogador ana = partida.getJogadores().get(0);
        Jogador bruno = partida.getJogadores().get(1);
        ana.adicionarPropriedade(propA);
        bruno.adicionarPropriedade(propB);

        ResultadoComando recusada = motor.executarNegociacao(
                partida.getId(), ana.getId(), bruno.getId(),
                List.of(propA.getId()), List.of(propB.getId()),
                new BigDecimal("50"), BigDecimal.ZERO, false
        );
        assertFalse(recusada.sucesso());

        ResultadoComando aceita = motor.executarNegociacao(
                partida.getId(), ana.getId(), bruno.getId(),
                List.of(propA.getId()), List.of(propB.getId()),
                new BigDecimal("50"), BigDecimal.ZERO, true
        );
        assertTrue(aceita.sucesso());
        assertEquals(bruno, propA.getProprietario());
        assertEquals(ana, propB.getProprietario());
        assertEquals(new BigDecimal("450"), ana.getSaldo());
        assertEquals(new BigDecimal("550"), bruno.getSaldo());
    }

    @Test
    void deveDeclararFalenciaEEncerrarPartidaComResumoDoVencedor() {
        FabricaTabuleiro fabrica = () -> new Tabuleiro(List.of(
                new CasaInicio(0, "Inicio"),
                new CasaImpostos(1, "Imposto Pesado", new BigDecimal("500")),
                new CasaDescanso(2, "Descanso")
        ));
        Partida partida = motor.criarPartida(
                doisJogadores(),
                ConfiguracaoJogo.construtor().saldoInicial(new BigDecimal("100")).construir(),
                fabrica,
                dadosFixos(new ResultadoDados(1, 0)),
                null,
                false
        );

        motor.lancarEMover(partida.getId());

        Jogador ana = partida.getJogadores().get(0);
        Jogador bruno = partida.getJogadores().get(1);
        assertInstanceOf(EstadoFalido.class, ana.getEstado());
        assertTrue(partida.isEncerrada());
        assertEquals(bruno, partida.getVencedor());

        ResumoPartida resumo = motor.obterResumo(partida.getId());
        assertTrue(resumo.encerrada());
        assertEquals("Bruno", resumo.nomeVencedor());
        assertEquals(2, resumo.classificacao().size());
        assertEquals("Bruno", resumo.classificacao().get(0).nome());
    }

    @Test
    void deveEncerrarPartidaQuandoAtingirLimiteDeRodadas() {
        FabricaTabuleiro fabrica = () -> new Tabuleiro(List.of(
                new CasaInicio(0, "Inicio"),
                new CasaDescanso(1, "Descanso"),
                new CasaDescanso(2, "Descanso 2")
        ));
        ConfiguracaoJogo config = ConfiguracaoJogo.construtor()
                .saldoInicial(new BigDecimal("1000"))
                .maximoRodadas(1)
                .estrategiaVitoria(new LimiteRodadasPatrimonioStrategy())
                .construir();
        Partida partida = motor.criarPartida(
                doisJogadores(),
                config,
                fabrica,
                dadosFixos(new ResultadoDados(1, 0), new ResultadoDados(1, 0)),
                null,
                false
        );

        motor.lancarEMover(partida.getId());
        motor.encerrarTurno(partida.getId());
        motor.lancarEMover(partida.getId());
        motor.encerrarTurno(partida.getId());

        assertTrue(partida.isEncerrada());
        assertNull(partida.getPropriedadePendenteCompra());
    }

    @Test
    void deveRecusarCompraDePropriedadeComSaldoInsuficiente() {
        Propriedade cara = new Propriedade(
                "Hotel Luxo",
                TipoPropriedade.ESTABELECIMENTO_COMERCIAL,
                new BigDecimal("500"),
                new BigDecimal("100"),
                new BigDecimal("200"),
                3,
                true,
                new AluguelMelhoradoStrategy()
        );
        FabricaTabuleiro fabrica = () -> new Tabuleiro(List.of(
                new CasaInicio(0, "Inicio"),
                new CasaPropriedade(1, cara)
        ));
        Partida partida = motor.criarPartida(
                doisJogadores(),
                ConfiguracaoJogo.construtor().saldoInicial(new BigDecimal("100")).construir(),
                fabrica,
                dadosFixos(new ResultadoDados(1, 0)),
                null,
                false
        );

        motor.lancarEMover(partida.getId());
        ResultadoComando resultado = motor.comprarPropriedadePendente(partida.getId());

        assertFalse(resultado.sucesso());
        assertNull(cara.getProprietario());
    }

    @Test
    void deveLiquidarPropriedadeAutomaticamenteParaEvitarFalencia() {
        Propriedade terreno = new Propriedade(
                "Terreno Sol",
                TipoPropriedade.TERRENO,
                new BigDecimal("400"),
                new BigDecimal("40"),
                new BigDecimal("100"),
                3,
                true,
                new AluguelMelhoradoStrategy()
        );
        FabricaTabuleiro fabrica = () -> new Tabuleiro(List.of(
                new CasaInicio(0, "Inicio"),
                new CasaImpostos(1, "Imposto Alto", new BigDecimal("250")),
                new CasaPropriedade(2, terreno)
        ));
        Partida partida = motor.criarPartida(
                doisJogadores(),
                ConfiguracaoJogo.construtor().saldoInicial(new BigDecimal("100")).construir(),
                fabrica,
                dadosFixos(new ResultadoDados(1, 0)),
                null,
                false
        );

        Jogador ana = partida.getJogadores().get(0);
        ana.adicionarPropriedade(terreno);

        motor.lancarEMover(partida.getId());

        assertFalse(ana.isFalido());
        assertNull(terreno.getProprietario());
        assertEquals(new BigDecimal("50.00"), ana.getSaldo());
    }

    @Test
    void deveVenderPropriedadeManualmenteAoBanco() {
        Propriedade bairro = new Propriedade(
                "Bairro Sul",
                TipoPropriedade.BAIRRO,
                new BigDecimal("300"),
                new BigDecimal("45"),
                new BigDecimal("100"),
                3,
                true,
                new AluguelMelhoradoStrategy()
        );
        FabricaTabuleiro fabrica = () -> new Tabuleiro(List.of(
                new CasaInicio(0, "Inicio"),
                new CasaPropriedade(1, bairro)
        ));
        Partida partida = motor.criarPartida(
                doisJogadores(),
                ConfiguracaoJogo.construtor().saldoInicial(new BigDecimal("100")).construir(),
                fabrica,
                dadosFixos(new ResultadoDados(1, 0)),
                null,
                false
        );

        Jogador ana = partida.getJogadores().get(0);
        ana.adicionarPropriedade(bairro);

        ResultadoComando venda = motor.venderPropriedadeAoBanco(partida.getId(), bairro.getId());

        assertTrue(venda.sucesso());
        assertNull(bairro.getProprietario());
        assertEquals(new BigDecimal("250.00"), ana.getSaldo());
    }

    @Test
    void deveCumprirTurnosNaPrisaoELiberarAposMaximoDeTurnos() {
        FabricaTabuleiro fabrica = () -> new Tabuleiro(List.of(
                new CasaInicio(0, "Inicio"),
                new CasaPrisao(1, "Prisao"),
                new CasaDescanso(2, "Descanso")
        ));
        Partida partida = motor.criarPartida(
                doisJogadores(),
                ConfiguracaoJogo.construtor().saldoInicial(new BigDecimal("500")).maximoTurnosPrisao(2).construir(),
                fabrica,
                dadosFixos(new ResultadoDados(1, 0), new ResultadoDados(1, 1), new ResultadoDados(1, 1)),
                null,
                false
        );

        Jogador ana = partida.getJogadores().get(0);
        motor.lancarEMover(partida.getId());
        assertInstanceOf(EstadoPreso.class, ana.getEstado());
        motor.encerrarTurno(partida.getId());

        motor.lancarEMover(partida.getId());
        motor.encerrarTurno(partida.getId());

        motor.lancarEMover(partida.getId());
        assertInstanceOf(EstadoPreso.class, ana.getEstado());
        assertEquals(1, ana.getTurnosPrisao());
        motor.encerrarTurno(partida.getId());

        motor.lancarEMover(partida.getId());
        motor.encerrarTurno(partida.getId());

        motor.lancarEMover(partida.getId());
        assertInstanceOf(EstadoAtivo.class, ana.getEstado());
        assertEquals(0, ana.getTurnosPrisao());
    }

    private List<MotorJogo.EntradaJogador> doisJogadores() {
        return List.of(
                new MotorJogo.EntradaJogador("Ana", "Cartola"),
                new MotorJogo.EntradaJogador("Bruno", "Carro")
        );
    }

    private Dados dadosFixos(ResultadoDados... lancamentos) {
        Queue<ResultadoDados> fila = new ArrayDeque<>(List.of(lancamentos));
        return () -> fila.size() > 1 ? fila.poll() : fila.peek();
    }
}
