package yags.external.leaderboard;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import yags.external.leaderboard.io.LeaderboardEntry;
import yags.player.io.PlayerId;

import java.util.List;

@Component
public class LeaderboardClient {

    private final RestClient client;

    public LeaderboardClient(@Qualifier("leaderboardRestClient") RestClient client) {
        this.client = client;
    }

    public Integer getLeaderboardPosition(PlayerId playerId) {
        return client.get()
                .uri("/getLeaderboardPosition/{playerId}", playerId)
                .retrieve()
                .body(Integer.class);
    }

    public List<LeaderboardEntry> getLeaderboard(int start, int end) {
        return client.get()
                .uri("/getLeaderboard/{startPosition}/{endPosition}", start, end)
                .retrieve()
                .body(new ParameterizedTypeReference<List<LeaderboardEntry>>() {
                });
    }

    public void updateLeaderboardScore(PlayerId playerId, int score) {
        client.get()
                .uri("/updateLeaderboardScore/{playerId}/score/{score}", playerId, score)
                .retrieve();
    }
}
