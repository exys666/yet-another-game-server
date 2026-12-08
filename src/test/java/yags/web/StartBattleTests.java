package yags.web;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.http.HttpStatus;
import yags.IntegrationTest;
import yags.battle.io.Battle;
import yags.common.io.ErrorMessage;
import yags.external.config.io.LevelConfig;
import yags.external.config.io.LevelId;
import yags.player.io.PlayerId;
import yags.test.ExternalServices;
import yags.test.TestClient;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@IntegrationTest
@DisplayName("startBattle/{playerId}/levelId/{levelId}")
class StartBattleTests {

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
    void shouldStartBattle() {
        // given
        var playerId = PlayerId.random();
        var levelId = LevelId.random();

        externalServices.mockConfig(List.of(new LevelConfig(levelId, "Level", 1)));

        // when
        var response = client.startBattleRaw(playerId, levelId);

        // then
        response.expectStatus().isEqualTo(HttpStatus.OK);

        var body = response.expectBody(Battle.class).returnResult().getResponseBody();
        assertThat(body.id()).isNotNull();
    }

    @Test
    void shouldFailedIfLevelNotFound() {
        // given
        var playerId = PlayerId.random();
        var levelId = LevelId.random();

        externalServices.mockConfig(List.of(new LevelConfig(LevelId.random(), "Other Level", 1)));

        // when
        var response = client.startBattleRaw(playerId, levelId);

        // then
        response.expectStatus().isEqualTo(HttpStatus.NOT_FOUND);

        var body = response.expectBody(ErrorMessage.class).returnResult().getResponseBody();
        assertThat(body).isEqualTo(new ErrorMessage("Level (%s) not found".formatted(levelId)));
    }

    @Test
    void shouldFailedIfLevelDailyLimitExceeded() {
        // given
        var playerId = PlayerId.random();
        var levelId = LevelId.random();

        externalServices.mockConfig(List.of(new LevelConfig(levelId, "Level", 1)));

        // when
        var response1 = client.startBattleRaw(playerId, levelId);
        var response2 = client.startBattleRaw(playerId, levelId);

        // then
        response1.expectStatus().isEqualTo(HttpStatus.OK);
        response2.expectStatus().isEqualTo(HttpStatus.PRECONDITION_FAILED);

        var body = response2.expectBody(ErrorMessage.class).returnResult().getResponseBody();
        assertThat(body).isEqualTo(new ErrorMessage("Player (%s) exceed daily level (%s) limit".formatted(playerId, levelId)));
    }
}
