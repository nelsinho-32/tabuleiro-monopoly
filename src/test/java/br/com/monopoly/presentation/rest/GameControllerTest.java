package br.com.monopoly.presentation.rest;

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
class GameControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldCreateGameRollDiceAndReturnSummary() throws Exception {
        String body = """
                {
                  "players": [
                    { "name": "Ana", "character": "Cartola" },
                    { "name": "Bruno", "character": "Carro" }
                  ],
                  "shuffleOrder": false
                }
                """;

        MvcResult created = mockMvc.perform(post("/api/games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.players.length()").value(2))
                .andExpect(jsonPath("$.currentPlayerName").value("Ana"))
                .andReturn();

        String json = created.getResponse().getContentAsString();
        Matcher matcher = Pattern.compile("\"matchId\":\"([^\"]+)\"").matcher(json);
        matcher.find();
        String matchId = matcher.group(1);

        mockMvc.perform(post("/api/games/" + matchId + "/roll"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.state.rolledThisTurn").value(true));

        mockMvc.perform(post("/api/games/" + matchId + "/end-turn"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currentPlayerName").value("Bruno"));

        mockMvc.perform(get("/api/games/" + matchId + "/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ranking.length()").value(2));
    }
}
