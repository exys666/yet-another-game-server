package yags.external.config.io;

import tools.jackson.databind.annotation.JsonDeserialize;
import tools.jackson.databind.annotation.JsonSerialize;

public record LevelConfig(

        @JsonSerialize(using = LevelId.Serializer.class)
        @JsonDeserialize(using = LevelId.Deserializer.class)
        LevelId id,
        String name,
        int maxAttempts
) {
}
