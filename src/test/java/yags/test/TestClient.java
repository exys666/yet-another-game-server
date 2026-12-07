package yags.test;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.test.web.servlet.client.RestTestClient;

@Component
@RequiredArgsConstructor
public class TestClient {

    private final RestTestClient client;

    public RestTestClient.ResponseSpec getPlayer(String playerId) {
        return client.get()
                .uri("/getPlayer/{playerId}", playerId)
                .exchange();
    }
}
