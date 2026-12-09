package com.sportradar.scoreboard.demo.model;

public record ScenarioResultDto(
        String name,
        int attempts,
        int succeeded,
        int failed,
        int uniqueIds,
        boolean consistent
) {
}
