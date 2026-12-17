package br.com.monopoly.aplicacao;

import java.util.List;

public record ResumoPartida(
        String partidaId,
        boolean encerrada,
        int totalRodadas,
        String nomeVencedor,
        String personagemVencedor,
        List<ClassificacaoJogador> classificacao
) {
}
