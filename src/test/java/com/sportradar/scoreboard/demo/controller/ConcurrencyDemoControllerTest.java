package com.sportradar.scoreboard.demo.controller;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ConcurrencyDemoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void scoreboardStaysConsistentUnderConcurrentAccess() throws Exception {
        mockMvc.perform(post("/api/demo/concurrency").param("threads", "200"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.threads").value(200))
                .andExpect(jsonPath("$.scenarios[*].name")
                        .value(contains("sameMatchStart", "distinctMatchStart", "sameMatchFinish")))
                .andExpect(jsonPath("$.scenarios[*].attempts").value(everyItem(is(200))))
                .andExpect(jsonPath("$.scenarios[*].succeeded").value(contains(1, 200, 1)))
                .andExpect(jsonPath("$.scenarios[*].failed").value(contains(199, 0, 199)))
                .andExpect(jsonPath("$.scenarios[*].uniqueIds").value(contains(1, 200, 1)))
                .andExpect(jsonPath("$.scenarios[*].consistent").value(everyItem(is(true))));

        mockMvc.perform(get("/api/matches"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void rejectsThreadCountOutOfRange() throws Exception {
        mockMvc.perform(post("/api/demo/concurrency").param("threads", "1"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/demo/concurrency").param("threads", "1001"))
                .andExpect(status().isBadRequest());
    }
}
