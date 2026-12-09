package com.sportradar.scoreboard.demo.service;

import com.sportradar.scoreboard.demo.model.MatchDto;
import java.util.List;

public interface ScoreboardService {

    MatchDto startMatch(String homeTeam, String awayTeam);

    MatchDto getMatch(Long id);

    MatchDto updateScore(Long id, int homeScore, int awayScore);

    void finishMatch(Long id);

    List<MatchDto> getSummary();

    List<MatchDto> getFinishedMatches();
}
