package com.sportradar.scoreboard.demo.model;

public record StartMatchRequest(
        String homeTeam,
        String awayTeam
) {}
