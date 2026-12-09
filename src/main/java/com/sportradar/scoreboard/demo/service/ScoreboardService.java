package com.sportradar.scoreboard.demo.service;

import com.sportradar.scoreboard.demo.exception.InvalidRequestException;
import com.sportradar.scoreboard.demo.exception.MatchConflictException;
import com.sportradar.scoreboard.demo.exception.MatchNotFoundException;
import com.sportradar.scoreboard.demo.model.MatchDto;
import com.sportradar.scoreboard.model.Match;
import com.sportradar.scoreboard.service.Scoreboard;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ScoreboardService {

    private final Scoreboard scoreboard;

    public MatchDto startMatch(String homeTeam, String awayTeam) {
        Long id;
        try {
            id = scoreboard.startMatch(homeTeam, awayTeam);
        } catch (IllegalArgumentException e) {
            throw new InvalidRequestException(e.getMessage());
        } catch (IllegalStateException e) {
            throw new MatchConflictException(e.getMessage());
        }
        return MatchDto.from(requireCurrentOrFinished(id));
    }

    public MatchDto getMatch(Long id) {
        return MatchDto.from(
                scoreboard.findMatch(id).orElseThrow(() -> new MatchNotFoundException(id)));
    }

    public MatchDto updateScore(Long id, int homeScore, int awayScore) {
        try {
            scoreboard.updateScore(id, homeScore, awayScore);
        } catch (IllegalArgumentException e) {
            throw translate(id, e);
        }
        return MatchDto.from(requireCurrentOrFinished(id));
    }

    public void finishMatch(Long id) {
        try {
            scoreboard.finishMatch(id);
        } catch (IllegalArgumentException e) {
            throw translate(id, e);
        }
    }

    public List<MatchDto> getSummary() {
        return toDtos(scoreboard.getSummary());
    }

    public List<MatchDto> getFinishedMatches() {
        return toDtos(scoreboard.getFinishedMatches());
    }

    private static List<MatchDto> toDtos(List<Match> matches) {
        return matches.stream().map(MatchDto::from).toList();
    }

    private RuntimeException translate(Long id, IllegalArgumentException e) {
        if (scoreboard.findMatch(id).isEmpty()) {
            return new MatchNotFoundException(id);
        }
        return new InvalidRequestException(e.getMessage());
    }

    private Match requireCurrentOrFinished(Long id) {
        return scoreboard.findMatch(id)
                .or(() -> scoreboard.getFinishedMatches().stream()
                        .filter(match -> match.id().equals(id))
                        .findFirst())
                .orElseThrow(() -> new MatchNotFoundException(id));
    }
}
