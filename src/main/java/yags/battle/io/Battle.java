package yags.battle.io;

import tools.jackson.databind.annotation.JsonDeserialize;
import tools.jackson.databind.annotation.JsonSerialize;

public record Battle(

        @JsonSerialize(using = BattleId.Serializer.class)
        @JsonDeserialize(using = BattleId.Deserializer.class)
        BattleId id
) {
}
