package yags.test;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.test.web.servlet.client.RestTestClient;
import yags.external.config.io.LevelId;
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

    public RestTestClient.ResponseSpec startBattle(PlayerId playerId, LevelId levelId) {
        return client.put()
                .uri("startBattle/{playerId}/levelId/{levelId}", playerId, levelId)
                .exchange();
    }
}
