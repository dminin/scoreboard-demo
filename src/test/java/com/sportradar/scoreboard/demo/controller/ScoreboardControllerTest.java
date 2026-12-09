package com.sportradar.scoreboard.demo.controller;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ScoreboardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void summaryFollowsTaskExample() throws Exception {
        playMatch("Mexico", "Canada", 0, 5);
        playMatch("Spain", "Brazil", 10, 2);
        playMatch("Germany", "France", 2, 2);
        playMatch("Uruguay", "Italy", 6, 6);
        playMatch("Argentina", "Australia", 3, 1);

        mockMvc.perform(get("/api/matches"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].homeTeam")
                        .value(contains("Uruguay", "Spain", "Mexico", "Argentina", "Germany")));
    }

    @Test
    void finishedMatchMovesToHistory() throws Exception {
        var id = playMatch("Mexico", "Canada", 0, 5);
        mockMvc.perform(get("/api/matches/{id}", id))
                .andExpect(jsonPath("$.finishedAt").doesNotExist());

        mockMvc.perform(post("/api/matches/{id}/finish", id)).andExpect(status().isNoContent());

        mockMvc.perform(get("/api/matches")).andExpect(jsonPath("$").isEmpty());
        mockMvc.perform(get("/api/matches/finished"))
                .andExpect(jsonPath("$[0].awayTeam").value("Canada"))
                .andExpect(jsonPath("$[0].awayScore").value(5))
                .andExpect(jsonPath("$[0].finishedAt").exists());
        mockMvc.perform(post("/api/matches/{id}/finish", id)).andExpect(status().isNotFound());
    }

    @Test
    void invalidRequestsReturnErrors() throws Exception {
        var id = playMatch("Spain", "Brazil", 1, 0);

        mockMvc.perform(post("/api/matches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(startJson("spain", "Portugal")))
                .andExpect(status().isConflict());
        mockMvc.perform(post("/api/matches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(startJson("Portugal", "PORTUGAL")))
                .andExpect(status().isBadRequest());
        mockMvc.perform(put("/api/matches/{id}/score", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(scoreJson(-1, 0)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Home score must not be negative: -1"));
        mockMvc.perform(get("/api/matches/{id}", 999)).andExpect(status().isNotFound());
    }

    private long playMatch(String home, String away, int homeScore, int awayScore)
            throws Exception {
        var body = mockMvc.perform(post("/api/matches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(startJson(home, away)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        var id = ((Number) JsonPath.read(body, "$.id")).longValue();
        mockMvc.perform(put("/api/matches/{id}/score", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(scoreJson(homeScore, awayScore)))
                .andExpect(status().isOk());
        return id;
    }

    private static String startJson(String home, String away) {
        return "{\"homeTeam\":\"%s\",\"awayTeam\":\"%s\"}".formatted(home, away);
    }

    private static String scoreJson(int home, int away) {
        return "{\"homeScore\":%d,\"awayScore\":%d}".formatted(home, away);
    }
}
