package yags.battle;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import yags.battle.io.BattleId;
import yags.external.config.io.LevelId;
import yags.player.io.PlayerId;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class BattleRepository {

    private final JdbcTemplate jdbcTemplate;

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
}
