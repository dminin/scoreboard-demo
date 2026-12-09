package com.sportradar.scoreboard.demo.service;

import com.sportradar.scoreboard.demo.model.ConcurrencyReportDto;

public interface ConcurrencyDemoService {

    ConcurrencyReportDto run(int threads);
}
