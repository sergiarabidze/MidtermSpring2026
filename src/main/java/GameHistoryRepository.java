import org.apache.ibatis.datasource.pooled.PooledDataSource;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.Configuration;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GameHistoryRepository {
    private static final String DEFAULT_JDBC_URL = "jdbc:h2:file:./data/uno-history;DB_CLOSE_DELAY=-1";

    private final SqlSessionFactory sqlSessionFactory;

    public GameHistoryRepository(SqlSessionFactory sqlSessionFactory) {
        this.sqlSessionFactory = sqlSessionFactory;
    }

    public static GameHistoryRepository forJdbcUrl(String jdbcUrl) {
        PooledDataSource dataSource = new PooledDataSource("org.h2.Driver", jdbcUrl, "", "");
        Environment environment = new Environment("uno", new JdbcTransactionFactory(), dataSource);
        Configuration configuration = new Configuration(environment);
        configuration.setMapUnderscoreToCamelCase(true);
        configuration.addMapper(GameHistoryMapper.class);
        return new GameHistoryRepository(new SqlSessionFactoryBuilder().build(configuration));
    }

    public static GameHistoryRepository defaultRepository(String explicitJdbcUrl) {
        String jdbcUrl = explicitJdbcUrl;
        if (jdbcUrl == null || jdbcUrl.trim().isEmpty()) {
            jdbcUrl = System.getProperty("uno.db.url");
        }
        if (jdbcUrl == null || jdbcUrl.trim().isEmpty()) {
            jdbcUrl = System.getenv("UNO_DB_URL");
        }
        if (jdbcUrl == null || jdbcUrl.trim().isEmpty()) {
            File dataDirectory = new File("data");
            if (!dataDirectory.exists()) {
                dataDirectory.mkdirs();
            }
            jdbcUrl = DEFAULT_JDBC_URL;
        }
        return forJdbcUrl(jdbcUrl);
    }

    public void initializeSchema() {
        try (SqlSession session = sqlSessionFactory.openSession()) {
            Connection connection = session.getConnection();
            for (String statementText : loadSchemaStatements()) {
                try (Statement statement = connection.createStatement()) {
                    statement.execute(statementText);
                }
            }
            session.commit();
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not initialize UNO history schema.", ex);
        }
    }

    public long saveGame(GameHistorySnapshot snapshot) {
        initializeSchema();
        try (SqlSession session = sqlSessionFactory.openSession(false)) {
            GameHistoryMapper mapper = session.getMapper(GameHistoryMapper.class);
            Map<Integer, Long> playerIdsByIndex = new HashMap<Integer, Long>();

            for (int i = 0; i < snapshot.playerNames().size(); i++) {
                Long playerId = findOrCreatePlayer(mapper, snapshot.playerNames().get(i));
                playerIdsByIndex.put(i, playerId);
            }

            int finalWinnerIndex = snapshot.finalWinnerIndex();
            Long finalWinnerPlayerId = finalWinnerIndex >= 0 ? playerIdsByIndex.get(finalWinnerIndex) : null;

            GameRecord game = new GameRecord();
            game.setStartedAt(snapshot.startedAt());
            game.setCompletedAt(snapshot.completedAt());
            game.setFinalWinnerPlayerId(finalWinnerPlayerId);
            game.setRoundsPlayed(snapshot.rounds().size());
            game.setSeed(snapshot.seed());
            game.setPlayerCount(snapshot.playerNames().size());
            mapper.insertGame(game);

            for (RoundHistory roundHistory : snapshot.rounds()) {
                RoundRecord round = new RoundRecord();
                round.setGameId(game.getId());
                round.setRoundNumber(roundHistory.roundNumber());
                round.setWinnerPlayerId(roundHistory.winnerIndex() >= 0 ? playerIdsByIndex.get(roundHistory.winnerIndex()) : null);
                round.setPointsAwarded(roundHistory.pointsAwarded());
                round.setTurnsTaken(roundHistory.turnsTaken());
                round.setSafetyLimitReached(roundHistory.safetyLimitReached());
                mapper.insertRound(round);
            }

            for (int i = 0; i < snapshot.finalScores().size(); i++) {
                ScoreRecord score = new ScoreRecord();
                score.setGameId(game.getId());
                score.setPlayerId(playerIdsByIndex.get(i));
                score.setFinalScore(snapshot.finalScores().get(i));
                mapper.insertScore(score);
            }

            session.commit();
            return game.getId();
        }
    }

    public List<RecentGameReport> recentGames(int limit) {
        initializeSchema();
        try (SqlSession session = sqlSessionFactory.openSession()) {
            return session.getMapper(GameHistoryMapper.class).recentGames(limit);
        }
    }

    public List<PlayerWinReport> playerWinCounts() {
        initializeSchema();
        try (SqlSession session = sqlSessionFactory.openSession()) {
            return session.getMapper(GameHistoryMapper.class).playerWinCounts();
        }
    }

    public List<HighScoreReport> highestScores(int limit) {
        initializeSchema();
        try (SqlSession session = sqlSessionFactory.openSession()) {
            return session.getMapper(GameHistoryMapper.class).highestScores(limit);
        }
    }

    private Long findOrCreatePlayer(GameHistoryMapper mapper, String name) {
        Long playerId = mapper.findPlayerIdByName(name);
        if (playerId != null) {
            return playerId;
        }
        PlayerRecord player = new PlayerRecord(name);
        mapper.insertPlayer(player);
        return player.getId();
    }

    private List<String> loadSchemaStatements() {
        InputStream stream = GameHistoryRepository.class.getClassLoader().getResourceAsStream("db/schema.sql");
        if (stream == null) {
            throw new IllegalStateException("Could not find db/schema.sql on the classpath.");
        }

        StringBuilder sql = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sql.append(line).append('\n');
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Could not read db/schema.sql.", ex);
        }

        ArrayList<String> statements = new ArrayList<String>();
        String[] parts = sql.toString().split(";");
        for (String part : parts) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) {
                statements.add(trimmed);
            }
        }
        return statements;
    }
}