# Football Scoreboard Demo

A Spring Boot app that shows the capabilities of the
[`com.sportradar:scoreboard`](https://github.com/dminin/sportradar-football-scoreboard-lib) library
through a REST API.

## Requirements

- JDK 21
- Maven 3.9+
- The `com.sportradar:scoreboard:1.0.0-SNAPSHOT` library in the local Maven repository
  (run `mvn install` in the library project)

## Build and run

```shell
mvn verify            # compile, Checkstyle, tests, JaCoCo report
mvn spring-boot:run   # start the app on http://localhost:8080
```

The JaCoCo report is in `target/site/jacoco/index.html`.

## REST API

| Method | Path                         | Description                                  | Success |
|--------|------------------------------|----------------------------------------------|---------|
| POST   | `/api/matches`               | Start a match                                | 201     |
| GET    | `/api/matches/{id}`          | Get a match in progress                      | 200     |
| PUT    | `/api/matches/{id}/score`    | Update the score                             | 200     |
| POST   | `/api/matches/{id}/finish`   | Finish a match                               | 204     |
| GET    | `/api/matches`               | Summary of the matches in progress           | 200     |
| GET    | `/api/matches/finished`      | Finished matches, most recent first          | 200     |
| POST   | `/api/demo/concurrency`      | Run the concurrency demo                     | 200     |

Request bodies:

```json
{"homeTeam": "Mexico", "awayTeam": "Canada"}
{"homeScore": 0, "awayScore": 5}
```

Response body (`finishedAt` is present only for a finished match):

```json
{
  "id": 1,
  "homeTeam": "Mexico",
  "awayTeam": "Canada",
  "homeScore": 0,
  "awayScore": 5,
  "startedAt": "2026-12-09T10:00:00Z",
  "finishedAt": "2026-12-09T11:30:00Z"
}
```

The summary is sorted by total score. Matches with the same total score are sorted by start
time, most recent first. The library normalizes team names (for example `"  argentina "`
becomes `"Argentina"`).

### Errors

Errors use the RFC 9457 `ProblemDetail` format.

| Status | Cause                                                        |
|--------|--------------------------------------------------------------|
| 400    | Invalid input, for example a negative score or a team that plays against itself |
| 404    | No match in progress with the given id                       |
| 409    | A team already plays in a match in progress                  |

### Concurrency demo

`POST /api/demo/concurrency?threads=50` runs 3 scenarios on a new `InMemoryScoreboard`, so the
main scoreboard does not change. All virtual threads wait on a latch and then start at the
same time. `threads` must be between 2 and 1000 (default 50), else the response is 400.

| Scenario             | What the threads do                | Expected result               |
|----------------------|------------------------------------|-------------------------------|
| `sameMatchStart`     | Start the same match               | 1 succeeds, the others fail   |
| `distinctMatchStart` | Start a different match each       | All succeed with unique ids   |
| `sameMatchFinish`    | Finish the same match              | 1 succeeds, the others fail   |

```json
{
  "threads": 50,
  "scenarios": [
    {"name": "sameMatchStart", "attempts": 50, "succeeded": 1, "failed": 49, "uniqueIds": 1, "consistent": true},
    {"name": "distinctMatchStart", "attempts": 50, "succeeded": 50, "failed": 0, "uniqueIds": 50, "consistent": true},
    {"name": "sameMatchFinish", "attempts": 50, "succeeded": 1, "failed": 49, "uniqueIds": 1, "consistent": true}
  ]
}
```

## Demo script

`http/scoreboard-demo.http` runs the full scenario: it starts 5 matches, updates the scores,
checks the summary order, finishes a match, checks the error responses and runs the
concurrency demo.

Open the file in IntelliJ IDEA, select the `local` environment
(`http/http-client.env.json`) and click **Run All**. The app must be running.

## Project structure

```
com.sportradar.scoreboard.demo
├── config       Scoreboard library bean
├── controller   REST endpoints
├── exception    Exceptions and the ProblemDetail handler
├── model        Request and response DTOs
└── service      Service interface and its implementation (impl)
```

## Code quality

- Checkstyle: Google style with 4-space indentation (`config/checkstyle/checkstyle.xml`).
  It runs in the `validate` phase, and any violation fails the build.
- JaCoCo: code coverage report on `mvn verify`.
