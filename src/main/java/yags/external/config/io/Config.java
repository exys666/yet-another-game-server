package yags.external.config.io;

import java.util.List;

public record Config(
        List<LevelConfig> levels
) {
}
