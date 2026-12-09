package com.sportradar.scoreboard.demo.model;

import java.util.List;

public record ConcurrencyReportDto(int threads, List<ScenarioResultDto> scenarios) {
}
