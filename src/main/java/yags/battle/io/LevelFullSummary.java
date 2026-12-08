package yags.battle.io;

import tools.jackson.databind.annotation.JsonDeserialize;
import tools.jackson.databind.annotation.JsonSerialize;
import yags.external.config.io.LevelId;

public record LevelFullSummary(
        @JsonSerialize(using = LevelId.Serializer.class)
        @JsonDeserialize(using = LevelId.Deserializer.class)
        LevelId id,
        String name,
        int playCount
) {
}
