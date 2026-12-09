package com.sportradar.scoreboard.demo.service.impl;

import com.sportradar.scoreboard.demo.exception.MatchNotFoundException;
import com.sportradar.scoreboard.demo.model.MatchDto;
import com.sportradar.scoreboard.demo.service.ScoreboardService;
import com.sportradar.scoreboard.model.Match;
import com.sportradar.scoreboard.service.Scoreboard;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ScoreboardServiceImpl implements ScoreboardService {

    private final Scoreboard scoreboard;

    @Override
    public MatchDto startMatch(String homeTeam, String awayTeam) {
        var id = scoreboard.startMatch(homeTeam, awayTeam);
        return MatchDto.from(requireMatch(id));
    }

    @Override
    public MatchDto getMatch(Long id) {
        return MatchDto.from(requireMatch(id));
    }

    @Override
    public MatchDto updateScore(Long id, int homeScore, int awayScore) {
        requireMatch(id);
        scoreboard.updateScore(id, homeScore, awayScore);
        return MatchDto.from(requireMatch(id));
    }

    @Override
    public void finishMatch(Long id) {
        requireMatch(id);
        scoreboard.finishMatch(id);
    }

    @Override
    public List<MatchDto> getSummary() {
        return toDtos(scoreboard.getSummary());
    }

    @Override
    public List<MatchDto> getFinishedMatches() {
        return toDtos(scoreboard.getFinishedMatches());
    }

    private static List<MatchDto> toDtos(List<Match> matches) {
        return matches.stream().map(MatchDto::from).toList();
    }

    private Match requireMatch(Long id) {
        return scoreboard.findMatch(id).orElseThrow(() -> new MatchNotFoundException(id));
    }
}
