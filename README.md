# UNO CLI

This is a command-line UNO-like game. Assignment 4 adds Maven build support, automated test execution through Maven, Java logging, Docker support, and exact build/run documentation.

## Requirements

- Java JDK 8 or newer
- Maven 3.8 or newer
- Docker, only for Docker commands

Check Java and Maven:

```bash
java -version
mvn -version
```

## Local Build

Compile the project:

```bash
mvn compile
```

## Local Test

Run the existing characterization checks through Maven/JUnit:

```bash
mvn test
```

The same self-test can also be run directly after packaging:

```bash
java -jar target/uno-cli-1.0.0.jar --self-test
```

## Local Run

Run a quiet bot game through Maven:

```bash
mvn exec:java -Dexec.args="--bots 3 --games 1 --quiet --seed 1"
```

Run an interactive game:

```bash
mvn exec:java -Dexec.args="--human --bots 2 --games 1"
```

Card input examples:

```text
R5   red 5
YS   yellow skip
BR   blue reverse
G+2  green draw two
W    wild
W4   wild draw four
draw draw a card
```

## Package Creation

Create the runnable JAR:

```bash
mvn package
```

Run the packaged application:

```bash
java -jar target/uno-cli-1.0.0.jar --bots 3 --games 1 --quiet --seed 1
```

## Logging

The game uses `java.util.logging`.

Logged event types include:

- game start
- player turn
- card played
- card drawn
- invalid input
- round end
- game end

Logs are written to:

```text
logs/uno.log
```

Normal CLI output is still printed separately for players.

## Docker Build

Build the Docker image:

```bash
docker build -t uno-cli .
```

## Docker Run

Run the default bot game:

```bash
docker run --rm uno-cli
```

Run with custom arguments:

```bash
docker run --rm uno-cli --bots 3 --games 1 --quiet --seed 1
```

## Legacy Scripts

The old scripts are still available for simple local use:

```bash
scripts/compile.sh
scripts/run.sh --bots 3 --games 1 --quiet --seed 1
scripts/test.sh
```

For Assignment 4 grading, prefer the Maven and Docker commands above.

## Rules

See `docs/rules.html` for the currently implemented game rules.

## Assignment 5 Persistence

Assignment 5 adds H2 + MyBatis persistence for game history. Normal game runs automatically save players, completed game records, rounds, final per-player scores, winners, and timestamps.

The default local database file is:

```text
data/uno-history.mv.db
```

Run a game and save history:

```bash
java -jar target/uno-cli-1.0.0.jar --bots 3 --games 1 --quiet --seed 1
```

Run without saving history:

```bash
java -jar target/uno-cli-1.0.0.jar --bots 3 --games 1 --quiet --seed 1 --no-save
```

List recent games:

```bash
java -jar target/uno-cli-1.0.0.jar --history
```

Show player win counts:

```bash
java -jar target/uno-cli-1.0.0.jar --wins
```

Show highest scores:

```bash
java -jar target/uno-cli-1.0.0.jar --high-scores
```

Persistence details are documented in `docs/database.md`.


## Final Project Rules And Reports

Final-project rule documentation:

```text
docs/rules-supported.md
docs/final-report.md
```

Run a multi-round target-score game:

```bash
java -jar target/uno-cli-1.0.0.jar --bots 3 --games 20 --target-score 500
```

Run all tests, including final-project rules and persistence tests:

```bash
mvn test
```

