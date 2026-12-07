package yags.external.player;

import org.junit.jupiter.api.Test;
import org.mockserver.client.MockServerClient;
import org.mockserver.model.MediaType;
import org.springframework.beans.factory.annotation.Autowired;
import yags.IntegrationTest;
import yags.external.player.exception.PlayerNotFoundException;
import yags.io.PlayerId;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockserver.model.HttpRequest.request;
import static org.mockserver.model.HttpResponse.response;
import static org.mockserver.verify.VerificationTimes.exactly;

@IntegrationTest
class PlayerProfileServiceTests {

    @Autowired
    PlayerProfileService playerProfileService;

    @Autowired
    MockServerClient mockServer;

    @Test
    void shouldCache() {
        // given
        var player1Id = PlayerId.random();
        var name1 = "PLAYER 1";

        var player2Id = PlayerId.random();
        var name2 = "PLAYER 2";

        mockServer.when(request().withMethod("GET").withPath("/getPlayerDisplayName/%s".formatted(player1Id)))
                .respond(response().withContentType(MediaType.APPLICATION_JSON).withBody(name1));

        mockServer.when(request().withMethod("GET").withPath("/getPlayerDisplayName/%s".formatted(player2Id)))
                .respond(response().withContentType(MediaType.APPLICATION_JSON).withBody(name2));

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

        mockServer.verify(request().withMethod("GET").withPath("/getPlayerDisplayName/%s".formatted(player1Id)), exactly(1));
        mockServer.verify(request().withMethod("GET").withPath("/getPlayerDisplayName/%s".formatted(player2Id)), exactly(1));
    }

    @Test
    void shouldThrowPlayerNotFoundException() {
        // given
        var playerId = PlayerId.random();

        mockServer.when(request().withMethod("GET").withPath("/getPlayerDisplayName/%s".formatted(playerId)))
                .respond(response().withStatusCode(404));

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
