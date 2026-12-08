package yags.test;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.test.web.servlet.client.RestTestClient;
import yags.battle.io.Battle;
import yags.battle.io.BattleId;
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

    public RestTestClient.ResponseSpec startBattleRaw(PlayerId playerId, LevelId levelId) {
        return client.put()
                .uri("/startBattle/{playerId}/levelId/{levelId}", playerId, levelId)
                .exchange();
    }

    public BattleId startBattle(PlayerId playerId, LevelId levelId) {
        var resp = startBattleRaw(playerId, levelId);

        resp.expectStatus().isEqualTo(HttpStatus.OK);
        return resp.expectBody(Battle.class).returnResult().getResponseBody().id();
    }

    public RestTestClient.ResponseSpec completeBattleRaw(PlayerId playerId, BattleId battleId, int score) {
        return client.put()
                .uri("/completeBattle/{playerId}/battleId/{battleId}/score/{score}", playerId, battleId, score)
                .exchange();
    }


}
