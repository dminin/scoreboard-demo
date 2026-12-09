package com.sportradar.scoreboard.demo.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.sportradar.scoreboard.model.Match;
import java.time.Instant;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record MatchDto(
        Long id,
        String homeTeam,
        String awayTeam,
        int homeScore,
        int awayScore,
        Instant startedAt,
        Instant finishedAt
) {

    public static MatchDto from(Match match) {
        return new MatchDto(
                match.id(),
                match.homeTeam(),
                match.awayTeam(),
                match.homeScore(),
                match.awayScore(),
                match.startedAt(),
                match.finishedAt());
    }
}
