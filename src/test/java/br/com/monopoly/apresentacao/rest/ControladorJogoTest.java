package br.com.monopoly.apresentacao.rest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ControladorJogoTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void deveCriarPartidaLancarDadosERetornarResumo() throws Exception {
        String corpo = """
                {
                  "jogadores": [
                    { "nome": "Ana", "personagem": "Cartola" },
                    { "nome": "Bruno", "personagem": "Carro" }
                  ],
                  "embaralharOrdem": false
                }
                """;

        MvcResult criada = mockMvc.perform(post("/api/partidas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.jogadores.length()").value(2))
                .andExpect(jsonPath("$.nomeJogadorAtual").value("Ana"))
                .andReturn();

        String json = criada.getResponse().getContentAsString();
        Matcher matcher = Pattern.compile("\"partidaId\":\"([^\"]+)\"").matcher(json);
        matcher.find();
        String partidaId = matcher.group(1);

        mockMvc.perform(post("/api/partidas/" + partidaId + "/lancar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sucesso").value(true))
                .andExpect(jsonPath("$.estado.dadosLancadosNoTurno").value(true));

        mockMvc.perform(post("/api/partidas/" + partidaId + "/encerrar-turno"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nomeJogadorAtual").value("Bruno"));

        mockMvc.perform(get("/api/partidas/" + partidaId + "/resumo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.classificacao.length()").value(2));
    }
}
