package yags.web;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.http.HttpStatus;
import yags.IntegrationTest;
import yags.common.io.ErrorMessage;
import yags.external.config.io.LevelConfig;
import yags.external.config.io.LevelId;
import yags.external.news.io.News;
import yags.external.news.io.Type;
import yags.player.io.Player;
import yags.player.io.PlayerId;
import yags.test.ExternalServices;
import yags.test.TestClient;

import java.time.Instant;
import java.util.List;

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

        externalServices.mockPlayerDisplayName(playerId, name);
        externalServices.mockConfig(List.of(
                new LevelConfig(LevelId.random(), "Level 1", 10),
                new LevelConfig(LevelId.random(), "Level 2", 20)
        ));
        externalServices.mockNews(news);

        // when
        var response = client.getPlayer(playerId);

        // then
        response.expectStatus().isEqualTo(HttpStatus.OK);

        var player = response.expectBody(Player.class).returnResult().getResponseBody();
        assertThat(player).isEqualTo(new Player(
                playerId,
                name,
                news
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
}
