package br.com.monopoly.dominio.padrao.command;

import br.com.monopoly.dominio.modelo.Partida;

public record ResultadoComando(boolean sucesso, String mensagem, Partida partida) {
}
