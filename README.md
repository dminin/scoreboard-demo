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

## Demo script

`http/scoreboard-demo.http` runs the full scenario: it starts 5 matches, updates the scores,
checks the summary order, finishes a match and checks the error responses.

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
