import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface GameHistoryMapper {
    @Select("SELECT id FROM players WHERE name = #{name}")
    Long findPlayerIdByName(@Param("name") String name);

    @Insert("INSERT INTO players(name) VALUES(#{name})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insertPlayer(PlayerRecord player);

    @Insert("INSERT INTO games(started_at, completed_at, final_winner_player_id, rounds_played, seed, player_count) "
            + "VALUES(#{startedAt}, #{completedAt}, #{finalWinnerPlayerId}, #{roundsPlayed}, #{seed}, #{playerCount})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insertGame(GameRecord game);

    @Insert("INSERT INTO rounds(game_id, round_number, winner_player_id, points_awarded, turns_taken, safety_limit_reached) "
            + "VALUES(#{gameId}, #{roundNumber}, #{winnerPlayerId}, #{pointsAwarded}, #{turnsTaken}, #{safetyLimitReached})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insertRound(RoundRecord round);

    @Insert("INSERT INTO scores(game_id, player_id, final_score) "
            + "VALUES(#{gameId}, #{playerId}, #{finalScore})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insertScore(ScoreRecord score);

    @Select("SELECT g.id AS game_id, "
            + "FORMATDATETIME(g.completed_at, 'yyyy-MM-dd HH:mm:ss') AS completed_at, "
            + "COALESCE(p.name, 'none') AS winner_name, "
            + "g.rounds_played AS rounds_played, "
            + "COALESCE(MAX(s.final_score), 0) AS winning_score "
            + "FROM games g "
            + "LEFT JOIN players p ON g.final_winner_player_id = p.id "
            + "LEFT JOIN scores s ON s.game_id = g.id "
            + "GROUP BY g.id, g.completed_at, p.name, g.rounds_played "
            + "ORDER BY g.completed_at DESC "
            + "LIMIT #{limit}")
    List<RecentGameReport> recentGames(@Param("limit") int limit);

    @Select("SELECT p.name AS player_name, COUNT(g.id) AS win_count "
            + "FROM players p "
            + "LEFT JOIN games g ON g.final_winner_player_id = p.id "
            + "GROUP BY p.id, p.name "
            + "ORDER BY win_count DESC, p.name ASC")
    List<PlayerWinReport> playerWinCounts();

    @Select("SELECT p.name AS player_name, s.final_score AS score, g.id AS game_id, "
            + "FORMATDATETIME(g.completed_at, 'yyyy-MM-dd HH:mm:ss') AS completed_at "
            + "FROM scores s "
            + "JOIN players p ON s.player_id = p.id "
            + "JOIN games g ON s.game_id = g.id "
            + "ORDER BY s.final_score DESC, g.completed_at DESC "
            + "LIMIT #{limit}")
    List<HighScoreReport> highestScores(@Param("limit") int limit);
}