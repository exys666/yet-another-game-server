package yags.web;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.http.HttpStatus;
import yags.IntegrationTest;
import yags.activity.ActivityService;
import yags.battle.io.LevelFullSummary;
import yags.common.io.ErrorMessage;
import yags.external.config.io.LevelConfig;
import yags.external.config.io.LevelId;
import yags.external.leaderboard.io.LeaderboardEntry;
import yags.external.leaderboard.io.LeaderboardFullEntry;
import yags.external.news.io.News;
import yags.external.news.io.Type;
import yags.player.io.Player;
import yags.player.io.PlayerId;
import yags.player.io.PlayerLeaderboard;
import yags.test.ExternalServices;
import yags.test.TestClient;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.stream.IntStream;

import static java.time.temporal.ChronoUnit.HOURS;
import static org.assertj.core.api.Assertions.assertThat;

@IntegrationTest
@DisplayName("getPlayer/{playerId}")
class GetPlayerTests {

    @Autowired
    TestClient client;

    @Autowired
    ExternalServices externalServices;

    @Autowired
    CacheManager cacheManager;

    @Autowired
    ActivityService activityService;

    @BeforeEach
    void cleanUpCache() {
        cacheManager.resetCaches();
    }

    @AfterEach
    void cleanUp() {
        externalServices.reset();
    }

    @Test
    void shouldGetPlayer() {
        // given
        var playerId = PlayerId.random();
        var name = "Joe Doe";

        var news = List.of(
                new News(Instant.now().minus(1, HOURS), Type.SERVICE_ANNOUNCEMENT, "MSG_1"),
                new News(Instant.now().minus(2, HOURS), Type.PROMOTION, "MSG_2"),
                new News(Instant.now().minus(3, HOURS), Type.TOURNAMENT, "MSG_3"),
                new News(Instant.now().minus(4, HOURS), Type.SERVICE_ANNOUNCEMENT, "MSG_4"),
                new News(Instant.now().minus(5, HOURS), Type.PROMOTION, "MSG_5")
        );

        var levels = (List.of(
                new LevelConfig(LevelId.random(), "Level 1", 10),
                new LevelConfig(LevelId.random(), "Level 2", 20)
        ));

        var top = List.of(
                new LeaderboardEntry(PlayerId.random(), 1000),
                new LeaderboardEntry(PlayerId.random(), 900),
                new LeaderboardEntry(PlayerId.random(), 800),
                new LeaderboardEntry(PlayerId.random(), 700),
                new LeaderboardEntry(PlayerId.random(), 600),
                new LeaderboardEntry(PlayerId.random(), 500),
                new LeaderboardEntry(PlayerId.random(), 400),
                new LeaderboardEntry(PlayerId.random(), 300),
                new LeaderboardEntry(PlayerId.random(), 200),
                new LeaderboardEntry(PlayerId.random(), 100)
        );

        var board = List.of(
                new LeaderboardEntry(PlayerId.random(), 100),
                new LeaderboardEntry(PlayerId.random(), 90),
                new LeaderboardEntry(playerId, 85),
                new LeaderboardEntry(PlayerId.random(), 80),
                new LeaderboardEntry(PlayerId.random(), 70)
        );


        externalServices.mockPlayerDisplayName(playerId, name);
        externalServices.mockAllPlayersDisplayName("Unknown");
        externalServices.mockLeaderboard(1, 10, top);
        externalServices.mockLeaderboard(18, 22, board);
        externalServices.mockLeaderboardPlayerPosition(playerId, 20);
        externalServices.mockConfig(levels);
        externalServices.mockNews(news);

        client.startBattle(playerId, levels.get(1).id());
        var lastActivity = activityService.getLatestActivity(playerId);

        // when
        var response = client.getPlayer(playerId);

        // then
        response.expectStatus().isEqualTo(HttpStatus.OK);

        var player = response.expectBody(Player.class).returnResult().getResponseBody();
        assertThat(player).isEqualTo(new Player(
                playerId,
                name,
                news,
                new PlayerLeaderboard(
                        convert(board, List.of("Unknown", "Unknown", "Joe Doe", "Unknown", "Unknown"), 18),
                        convert(top, Collections.nCopies(10, "Unknown"), 1)
                ),
                List.of(
                        new LevelFullSummary(levels.get(0).id(), levels.get(0).name(), 0),
                        new LevelFullSummary(levels.get(1).id(), levels.get(1).name(), 1)
                ),
                lastActivity.orElseThrow()
        ));
    }

    @Test
    void shouldHandlePlayerNotFound() {
        // given
        var playerId = PlayerId.random();

        externalServices.mockPlayerDisplayNameNotFound(playerId);

        // when
        var response = client.getPlayer(playerId);

        // then
        response.expectStatus().isEqualTo(HttpStatus.NOT_FOUND);

        var body = response.expectBody(ErrorMessage.class).returnResult().getResponseBody();
        assertThat(body).isEqualTo(new ErrorMessage("Player (%s) not found".formatted(playerId)));
    }

    private List<LeaderboardFullEntry> convert(List<LeaderboardEntry> board, List<String> names, int startPosition) {
        return IntStream.range(0, board.size())
                .mapToObj(i -> {
                    var entry = board.get(i);
                    return new LeaderboardFullEntry(
                            entry.playerId(),
                            i + startPosition,
                            entry.score(),
                            names.get(i)
                    );
                })
                .toList();
    }


}
