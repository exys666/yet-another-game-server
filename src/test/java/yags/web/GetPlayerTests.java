package yags.web;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import yags.IntegrationTest;
import yags.test.TestClient;

import static org.assertj.core.api.Assertions.assertThat;

@IntegrationTest
@DisplayName("getPlayer/{playerId}")
class GetPlayerTests {

    @Test
    void shouldGetPlayer(TestClient client) {
        // given

        // when
        var response = client.getPlayer("ABC");

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }
}
