package yags.player.io;

import tools.jackson.databind.annotation.JsonDeserialize;
import tools.jackson.databind.annotation.JsonSerialize;
import yags.battle.io.LevelFullSummary;
import yags.external.news.io.News;

import java.time.Instant;
import java.util.List;

public record Player(

        @JsonSerialize(using = PlayerId.Serializer.class)
        @JsonDeserialize(using = PlayerId.Deserializer.class)
        PlayerId id,
        String displayName,
        List<News> news,
        PlayerLeaderboard leaderboard,
        List<LevelFullSummary> levels,
        Instant activity
) {
}
