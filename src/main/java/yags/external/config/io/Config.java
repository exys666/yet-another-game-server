package yags.external.config.io;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.List;
import java.util.Optional;

public record Config(
        List<LevelConfig> levels
) {

    @JsonIgnore
    public Optional<LevelConfig> findLevel(LevelId id) {
        return levels.stream()
                .filter(level -> level.id().equals(id))
                .findFirst();
    }
}
