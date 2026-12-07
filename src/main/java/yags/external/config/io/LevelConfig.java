package yags.external.config.io;

import java.util.UUID;

public record LevelConfig(
        UUID id,
        String name,
        int maxAttempts
) {
}
