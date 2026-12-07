package yags.test;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.test.web.servlet.client.RestTestClient;
import yags.player.io.PlayerId;

@Component
@RequiredArgsConstructor
public class TestClient {

    private final RestTestClient client;

    public RestTestClient.ResponseSpec getPlayer(PlayerId playerId) {
        return client.get()
                .uri("/getPlayer/{playerId}", playerId)
                .exchange();
    }
}
