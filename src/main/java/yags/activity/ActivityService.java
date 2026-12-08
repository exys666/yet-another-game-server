package yags.activity;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import yags.player.io.PlayerId;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ActivityService {

    private final JdbcTemplate jdbcTemplate;

    public Optional<Instant> getLatestActivity(PlayerId playerId) {
        var results = jdbcTemplate.query("""
                        SELECT timestamp
                        FROM activities
                        WHERE player_id = ?;
                        """,
                (rs, num) -> rs.getObject("timestamp", OffsetDateTime.class).toInstant(),
                playerId.value());

        if (results.isEmpty()) {
            return Optional.empty();
        }

        return Optional.of(results.getFirst());
    }

    public void recordActivity(PlayerId playerId) {
        jdbcTemplate.update("""
                        INSERT INTO activities (player_id)
                        VALUES (?)
                        ON CONFLICT (player_id)
                        DO UPDATE
                        SET timestamp = EXCLUDED.timestamp;
                        """,
                playerId.value()
        );
    }
}
