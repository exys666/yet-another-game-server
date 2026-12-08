package yags.external.leaderboard.io;

import tools.jackson.databind.annotation.JsonDeserialize;
import tools.jackson.databind.annotation.JsonSerialize;
import yags.player.io.PlayerId;

public record LeaderboardEntry(

        @JsonSerialize(using = PlayerId.Serializer.class)
        @JsonDeserialize(using = PlayerId.Deserializer.class)
        PlayerId playerId,
        int score
) {
}
