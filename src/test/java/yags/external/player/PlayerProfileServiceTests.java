package yags.external.player;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import yags.IntegrationTest;
import yags.external.player.exception.PlayerNotFoundException;
import yags.player.io.PlayerId;
import yags.test.ExternalServices;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@IntegrationTest
class PlayerProfileServiceTests {

    @Autowired
    PlayerProfileService playerProfileService;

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
    void shouldCache() {
        // given
        var player1Id = PlayerId.random();
        var name1 = "PLAYER 1";

        var player2Id = PlayerId.random();
        var name2 = "PLAYER 2";

        externalServices.mockPlayerDisplayName(player1Id, name1);
        externalServices.mockPlayerDisplayName(player2Id, name2);

        // when
        var name1_1 = playerProfileService.getPlayerDisplayName(player1Id);
        var name1_2 = playerProfileService.getPlayerDisplayName(player1Id);

        var name2_1 = playerProfileService.getPlayerDisplayName(player2Id);
        var name2_2 = playerProfileService.getPlayerDisplayName(player2Id);


        // then
        assertThat(name1_1).isEqualTo(name1);
        assertThat(name1_2).isEqualTo(name1);

        assertThat(name2_1).isEqualTo(name2);
        assertThat(name2_2).isEqualTo(name2);

        externalServices.verifyGePlayerProfileCalledOnce(player1Id);
        externalServices.verifyGePlayerProfileCalledOnce(player2Id);
    }

    @Test
    void shouldThrowPlayerNotFoundException() {
        // given
        var playerId = PlayerId.random();

        externalServices.mockPlayerDisplayNameNotFound(playerId);

        // when
        assertThatThrownBy(() -> {
            playerProfileService.getPlayerDisplayName(playerId);
        })
                // then
                .isInstanceOfSatisfying(PlayerNotFoundException.class, ex -> {
                    assertThat(ex.getPlayerId()).isEqualTo(playerId);
                });
    }
}
