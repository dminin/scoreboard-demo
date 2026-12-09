package com.sportradar.scoreboard.demo.controller;

import com.sportradar.scoreboard.demo.model.MatchDto;
import com.sportradar.scoreboard.demo.model.StartMatchRequest;
import com.sportradar.scoreboard.demo.model.UpdateScoreRequest;
import com.sportradar.scoreboard.demo.service.ScoreboardService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/matches")
@RequiredArgsConstructor
public class ScoreboardController {

    private final ScoreboardService scoreboardService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MatchDto startMatch(@RequestBody StartMatchRequest request) {
        return scoreboardService.startMatch(request.homeTeam(), request.awayTeam());
    }

    @GetMapping("/{id}")
    public MatchDto getMatch(@PathVariable Long id) {
        return scoreboardService.getMatch(id);
    }

    @PutMapping("/{id}/score")
    public MatchDto updateScore(@PathVariable Long id, @RequestBody UpdateScoreRequest request) {
        return scoreboardService.updateScore(id, request.homeScore(), request.awayScore());
    }

    @PostMapping("/{id}/finish")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void finishMatch(@PathVariable Long id) {
        scoreboardService.finishMatch(id);
    }

    @GetMapping
    public List<MatchDto> getSummary() {
        return scoreboardService.getSummary();
    }

    @GetMapping("/finished")
    public List<MatchDto> getFinishedMatches() {
        return scoreboardService.getFinishedMatches();
    }
}
