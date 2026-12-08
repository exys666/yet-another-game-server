package yags.test;

import lombok.RequiredArgsConstructor;
import org.mockserver.client.MockServerClient;
import org.mockserver.model.MediaType;
import org.mockserver.verify.VerificationTimes;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;
import yags.external.config.io.Config;
import yags.external.config.io.LevelConfig;
import yags.external.leaderboard.io.LeaderboardEntry;
import yags.external.news.io.News;
import yags.player.io.PlayerId;

import java.util.List;

import static org.mockserver.model.HttpRequest.request;
import static org.mockserver.model.HttpResponse.response;
import static org.mockserver.verify.VerificationTimes.exactly;

@Component
@RequiredArgsConstructor
public class ExternalServices {

    private final MockServerClient mockServer;
    private final ObjectMapper objectMapper;

    public void reset() {
        mockServer.reset();
    }

    public void mockPlayerDisplayName(PlayerId playerId, String name) {
        mockServer.when(request().withMethod("GET").withPath("/getPlayerDisplayName/%s".formatted(playerId)))
                .respond(response().withContentType(MediaType.APPLICATION_JSON).withBody(name));
    }

    public void mockAllPlayersDisplayName(String name) {
        mockServer.when(request().withMethod("GET").withPath("/getPlayerDisplayName/[^/]+"))
                .respond(response().withContentType(MediaType.APPLICATION_JSON).withBody(name));
    }

    public void mockPlayerDisplayNameNotFound(PlayerId playerId) {
        mockServer.when(request().withMethod("GET").withPath("/getPlayerDisplayName/%s".formatted(playerId)))
                .respond(response().withStatusCode(404));
    }

    public void mockConfig(List<LevelConfig> levels) {
        var config = new Config(levels);

        mockServer.when(request().withMethod("GET").withPath("/getConfig"))
                .respond(response()
                        .withContentType(MediaType.APPLICATION_JSON)
                        .withBody(objectMapper.writeValueAsString(config)));
    }

    public void mockNews(List<News> news) {
        mockServer.when(request().withMethod("GET").withPath("/getNews/5"))
                .respond(response()
                        .withContentType(MediaType.APPLICATION_JSON)
                        .withBody(objectMapper.writeValueAsString(news)));
    }

    public void mockLeaderboard(int start, int end, List<LeaderboardEntry> board) {
        mockServer.when(request().withMethod("GET").withPath("/getLeaderboard/%d/%d".formatted(start, end)))
                .respond(response()
                        .withContentType(MediaType.APPLICATION_JSON)
                        .withBody(objectMapper.writeValueAsString(board)));
    }

    public void mockLeaderboardPlayerPosition(PlayerId playerId, int position) {
        mockServer.when(request().withMethod("GET").withPath("/getLeaderboardPosition/%s".formatted(playerId)))
                .respond(response()
                        .withContentType(MediaType.APPLICATION_JSON)
                        .withBody(String.valueOf(position)));
    }

    public void verifyGetNewsCalledOnce() {
        mockServer.verify(request().withMethod("GET").withPath("/getNews/5"), exactly(1));
    }

    public void verifyGeConfigCalledOnce() {
        mockServer.verify(request().withMethod("GET").withPath("/getConfig"), exactly(1));
    }

    public void verifyGePlayerProfileCalledOnce(PlayerId playerId) {
        mockServer.verify(request().withMethod("GET").withPath("/getPlayerDisplayName/%s".formatted(playerId)), exactly(1));
    }

    public void verifyGetLeaderboardCalled(int start, int end, VerificationTimes times) {
        mockServer.verify(request().withMethod("GET").withPath("/getLeaderboard/%d/%d".formatted(start, end)), times);
    }

    public void verifyGetLeaderboardPlayerPositionCalled(PlayerId playerId, VerificationTimes times) {
        mockServer.verify(request().withMethod("GET").withPath("/getLeaderboardPosition/%s".formatted(playerId)), times);
    }
}
