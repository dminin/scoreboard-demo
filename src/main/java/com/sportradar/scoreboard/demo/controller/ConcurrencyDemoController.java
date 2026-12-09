package com.sportradar.scoreboard.demo.controller;

import com.sportradar.scoreboard.demo.model.ConcurrencyReportDto;
import com.sportradar.scoreboard.demo.service.ConcurrencyDemoService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/demo")
@RequiredArgsConstructor
public class ConcurrencyDemoController {

    private final ConcurrencyDemoService concurrencyDemoService;

    @PostMapping("/concurrency")
    public ConcurrencyReportDto runConcurrencyDemo(
            @RequestParam(defaultValue = "50") int threads) {
        return concurrencyDemoService.run(threads);
    }
}
