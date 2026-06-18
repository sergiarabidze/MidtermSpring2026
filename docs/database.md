# UNO Game History Persistence

Assignment 5 adds structured persistence for UNO game results.

## Selected Tools

- Database: H2
- Persistence mapper: MyBatis
- Schema location: `src/main/resources/db/schema.sql`
- Repository layer: `GameHistoryRepository`
- Mapper layer: `GameHistoryMapper`

MyBatis is used as the structured persistence mapper. Game logic does not contain raw SQL. SQL is isolated in the mapper and schema files.

## Stored Data

The schema stores:

- players in `players`
- games in `games`
- rounds in `rounds`
- final per-player scores in `scores`
- winner references through `final_winner_player_id` and `winner_player_id`
- timestamps through `started_at` and `completed_at`

The default local database file is created at:

```text
data/uno-history.mv.db
```

This file is ignored by Git because it is local runtime data.

## Run Persistence Tests

```bash
mvn test
```

The persistence test uses an isolated in-memory H2 database:

```text
jdbc:h2:mem:uno_history_<unique_id>;DB_CLOSE_DELAY=-1
```

It does not require a manually configured local database.

## Save Game History

Game history is saved automatically after a normal game run:

```bash
java -jar target/uno-cli-1.0.0.jar --bots 3 --games 1 --quiet --seed 1
```

To run without saving:

```bash
java -jar target/uno-cli-1.0.0.jar --bots 3 --games 1 --quiet --seed 1 --no-save
```

## Query Reports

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

## Custom Database URL

Use `--db` to point to a different H2 database:

```bash
java -jar target/uno-cli-1.0.0.jar --history --db "jdbc:h2:file:./data/uno-history;DB_CLOSE_DELAY=-1"
```

The same can be configured through the `UNO_DB_URL` environment variable or the `uno.db.url` Java system property.