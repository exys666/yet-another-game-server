package yags.battle;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import yags.battle.io.BattleId;
import yags.battle.io.LevelSummary;
import yags.external.config.io.LevelId;
import yags.player.io.PlayerId;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class BattleRepository {

    private final JdbcTemplate jdbcTemplate;

    public List<LevelSummary> getLevelsSummary(PlayerId playerId) {
        return jdbcTemplate.query("""
                        SELECT level_id, counter
                        FROM daily_levels
                        WHERE play_date = ?
                        AND player_id = ?;
                        """,
                (rs, num) -> new LevelSummary(
                        new LevelId(rs.getObject("level_id", UUID.class)),
                        rs.getInt("counter")
                ),
                LocalDate.now(),
                playerId.value()
        );
    }

    @Transactional
    public void cleanUpOldDailyLimits() {
        jdbcTemplate.update("""
                DELETE FROM daily_levels
                WHERE play_date < CURRENT_DATE - INTERVAL '3 days'
                """);
    }

    public Optional<BattleId> startBattle(PlayerId playerId, LevelId levelId, LocalDate date, int dailyLimit) {
        var result = jdbcTemplate.query("""
                        WITH player AS (
                            INSERT INTO daily_levels (play_date, player_id, level_id)
                            VALUES (?, ?, ?)
                            ON CONFLICT (play_date, player_id, level_id)
                            DO UPDATE
                            SET counter = daily_levels.counter + 1
                            WHERE daily_levels.counter < ?
                            RETURNING player_id
                        ),
                        battle AS (
                            INSERT INTO battles (player_id, battle_id)
                            SELECT player.player_id, gen_random_uuid()
                            FROM player
                            ON CONFLICT (player_id)
                            DO UPDATE
                            SET battle_id = EXCLUDED.battle_id
                            RETURNING battle_id
                        )
                        SELECT battle_id
                        FROM battle;
                        """,
                (rs, num) -> rs.getObject("battle_id", UUID.class),
                date,
                playerId.value(),
                levelId.value(),
                dailyLimit
        );

        if (result.isEmpty()) {
            return Optional.empty();
        }

        return Optional.of(new BattleId(result.getFirst()));
    }

    public Optional<BattleId> findBattle(PlayerId playerId, BattleId battleId) {
        var result = jdbcTemplate.query("""
                        SELECT battle_id
                        FROM battles
                        WHERE player_id = ?
                        AND battle_id = ?
                        FOR UPDATE;
                        """,
                (rs, num) -> rs.getObject("battle_id", UUID.class),
                playerId.value(),
                battleId.value()
        );

        if (result.isEmpty()) {
            return Optional.empty();
        }

        return Optional.of(new BattleId(result.getFirst()));
    }

    public void endBattle(PlayerId playerId, BattleId battleId) {
        var deleted = jdbcTemplate.update("""
                        DELETE FROM battles
                        WHERE player_id = ?
                        AND battle_id = ?
                        """,
                playerId.value(),
                battleId.value()
        );
        if (deleted != 1) {
            throw new IllegalStateException("Expected 1 deleted row in `battles` table, but was %d".formatted(deleted));
        }
    }
}
