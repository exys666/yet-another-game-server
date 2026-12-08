package yags.web;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.http.HttpStatus;
import yags.IntegrationTest;
import yags.battle.io.BattleId;
import yags.battle.io.CompletedBattle;
import yags.common.io.ErrorMessage;
import yags.external.config.io.LevelConfig;
import yags.external.config.io.LevelId;
import yags.player.io.PlayerId;
import yags.test.ExternalServices;
import yags.test.TestClient;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@IntegrationTest
@DisplayName("completeBattle/{playerId}/battleId/{battleId}/score/{score}")
class CompleteBattleTests {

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
    void shouldCompleteBattle() {
        // given
        var playerId = PlayerId.random();
        var levelId = LevelId.random();

        externalServices.mockConfig(List.of(new LevelConfig(levelId, "Level", 1)));
        externalServices.mockLeaderboardPlayerPosition(playerId, 666);

        var battleId = client.startBattle(playerId, levelId);

        // when
        var response = client.completeBattleRaw(playerId, battleId, 100);

        // then
        response.expectStatus().isEqualTo(HttpStatus.OK);

        var body = response.expectBody(CompletedBattle.class).returnResult().getResponseBody();
        assertThat(body.leaderboardPosition()).isEqualTo(666);
    }

    @Test
    void shouldFailedCompleteBattleTwice() {
        // given
        var playerId = PlayerId.random();
        var levelId = LevelId.random();

        externalServices.mockConfig(List.of(new LevelConfig(levelId, "Level", 1)));

        var battleId = client.startBattle(playerId, levelId);

        // when
        var response1 = client.completeBattleRaw(playerId, battleId, 100);
        var response2 = client.completeBattleRaw(playerId, battleId, 100);

        // then
        response1.expectStatus().isEqualTo(HttpStatus.OK);
        response2.expectStatus().isEqualTo(HttpStatus.NOT_FOUND);

        var body = response2.expectBody(ErrorMessage.class).returnResult().getResponseBody();
        assertThat(body).isEqualTo(new ErrorMessage("Battle (%s) not found".formatted(battleId)));
    }

    @Test
    void shouldFailedIfBattleNotFound() {
        // given
        var playerId = PlayerId.random();
        var levelId = LevelId.random();
        var battleId = BattleId.random();

        externalServices.mockConfig(List.of(new LevelConfig(levelId, "Level", 1)));

        // when
        var response = client.completeBattleRaw(playerId, battleId, 100);

        // then
        response.expectStatus().isEqualTo(HttpStatus.NOT_FOUND);

        var body = response.expectBody(ErrorMessage.class).returnResult().getResponseBody();
        assertThat(body).isEqualTo(new ErrorMessage("Battle (%s) not found".formatted(battleId)));
    }

}
