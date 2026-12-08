package yags.external.leaderboard.io;

import tools.jackson.databind.annotation.JsonDeserialize;
import tools.jackson.databind.annotation.JsonSerialize;
import yags.player.io.PlayerId;

public record LeaderboardFullEntry(

        @JsonSerialize(using = PlayerId.Serializer.class)
        @JsonDeserialize(using = PlayerId.Deserializer.class)
        PlayerId playerId,
        int position,
        int score,
        String name
) {
}
