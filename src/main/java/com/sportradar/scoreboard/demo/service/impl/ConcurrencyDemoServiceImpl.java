package com.sportradar.scoreboard.demo.service.impl;

import com.sportradar.scoreboard.demo.model.ConcurrencyReportDto;
import com.sportradar.scoreboard.demo.model.ScenarioResultDto;
import com.sportradar.scoreboard.demo.service.ConcurrencyDemoService;
import com.sportradar.scoreboard.service.impl.InMemoryScoreboard;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.IntFunction;
import java.util.stream.IntStream;
import org.springframework.stereotype.Service;

@Service
public class ConcurrencyDemoServiceImpl implements ConcurrencyDemoService {

    private static final int MIN_THREADS = 2;
    private static final int MAX_THREADS = 1000;

    @Override
    public ConcurrencyReportDto run(int threads) {
        if (threads < MIN_THREADS || threads > MAX_THREADS) {
            throw new IllegalArgumentException(
                    "threads must be between " + MIN_THREADS + " and " + MAX_THREADS);
        }
        return new ConcurrencyReportDto(threads, List.of(
                sameMatchStart(threads),
                distinctMatchStart(threads),
                sameMatchFinish(threads)));
    }

    private static ScenarioResultDto sameMatchStart(int threads) {
        var scoreboard = new InMemoryScoreboard();
        var ids = runConcurrently(threads, i -> scoreboard.startMatch("Mexico", "Canada"));
        var consistent = ids.size() == 1 && scoreboard.getSummary().size() == 1;
        return toResult("sameMatchStart", threads, ids, consistent);
    }

    private static ScenarioResultDto distinctMatchStart(int threads) {
        var scoreboard = new InMemoryScoreboard();
        var ids = runConcurrently(threads, i -> scoreboard.startMatch("Home " + i, "Away " + i));
        var consistent = ids.size() == threads
                && new HashSet<>(ids).size() == threads
                && scoreboard.getSummary().size() == threads;
        return toResult("distinctMatchStart", threads, ids, consistent);
    }

    private static ScenarioResultDto sameMatchFinish(int threads) {
        var scoreboard = new InMemoryScoreboard();
        var id = scoreboard.startMatch("Spain", "Brazil");
        var ids = runConcurrently(threads, i -> {
            scoreboard.finishMatch(id);
            return id;
        });
        var consistent = ids.size() == 1
                && scoreboard.getSummary().isEmpty()
                && scoreboard.getFinishedMatches().size() == 1;
        return toResult("sameMatchFinish", threads, ids, consistent);
    }

    private static List<Long> runConcurrently(int threads, IntFunction<Long> task) {
        var startSignal = new CountDownLatch(1);
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            var futures = IntStream.range(0, threads)
                    .mapToObj(i -> executor.submit(() -> {
                        startSignal.await();
                        return task.apply(i);
                    }))
                    .toList();
            startSignal.countDown();
            return futures.stream()
                    .map(ConcurrencyDemoServiceImpl::resultOrNull)
                    .filter(Objects::nonNull)
                    .toList();
        }
    }

    private static Long resultOrNull(Future<Long> future) {
        try {
            return future.get();
        } catch (ExecutionException e) {
            return null;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Concurrency demo was interrupted", e);
        }
    }

    private static ScenarioResultDto toResult(
            String name, int attempts, List<Long> ids, boolean consistent) {
        return new ScenarioResultDto(
                name,
                attempts,
                ids.size(),
                attempts - ids.size(),
                new HashSet<>(ids).size(),
                consistent);
    }
}
