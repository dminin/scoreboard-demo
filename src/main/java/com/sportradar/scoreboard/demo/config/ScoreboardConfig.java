package com.sportradar.scoreboard.demo.config;

import com.sportradar.scoreboard.service.Scoreboard;
import com.sportradar.scoreboard.service.impl.InMemoryScoreboard;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ScoreboardConfig {

    @Bean
    public Scoreboard scoreboard() {
        return new InMemoryScoreboard();
    }
}
