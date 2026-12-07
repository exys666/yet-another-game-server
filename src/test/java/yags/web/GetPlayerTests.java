package yags.web;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import yags.IntegrationTest;
import yags.test.TestClient;

@IntegrationTest
@DisplayName("getPlayer/{playerId}")
class GetPlayerTests {

    @Autowired
    TestClient client;

    @Test
    void shouldGetPlayer() {
        // given

        // when
        var response = client.getPlayer("ABC");

        // then
        response.expectStatus().is2xxSuccessful();
    }
}
