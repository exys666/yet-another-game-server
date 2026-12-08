package yags.external.leaderboard;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import yags.IntegrationTest;
import yags.external.leaderboard.io.LeaderboardEntry;
import yags.external.leaderboard.io.LeaderboardFullEntry;
import yags.player.io.PlayerId;
import yags.test.ExternalServices;

import java.util.List;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockserver.verify.VerificationTimes.exactly;

@IntegrationTest
class LeaderboardServiceTests {

    @Autowired
    LeaderboardService leaderboardService;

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
    void shouldCacheTopLeaderboard() {
        // given
        var top = List.of(
                new LeaderboardEntry(PlayerId.random(), 1000),
                new LeaderboardEntry(PlayerId.random(), 900),
                new LeaderboardEntry(PlayerId.random(), 800),
                new LeaderboardEntry(PlayerId.random(), 700),
                new LeaderboardEntry(PlayerId.random(), 600),
                new LeaderboardEntry(PlayerId.random(), 500),
                new LeaderboardEntry(PlayerId.random(), 400),
                new LeaderboardEntry(PlayerId.random(), 300),
                new LeaderboardEntry(PlayerId.random(), 200),
                new LeaderboardEntry(PlayerId.random(), 100)
        );

        externalServices.mockLeaderboard(1, 10, top);
        externalServices.mockAllPlayersDisplayName("Unknown");

        // when
        var top1 = leaderboardService.getTop10();
        var top2 = leaderboardService.getTop10();

        // then
        var expectedTop = convert(top, 1);

        assertThat(top1).isEqualTo(expectedTop);
        assertThat(top2).isEqualTo(expectedTop);

        externalServices.verifyGetLeaderboardCalled(1, 10, exactly(1));
    }

    @Test
    void shouldUpdateTopLeaderboardCacheIfPlayerInTop() {
        // given
        var playerId = PlayerId.random();
        var top = List.of(
                new LeaderboardEntry(PlayerId.random(), 1000),
                new LeaderboardEntry(PlayerId.random(), 900),
                new LeaderboardEntry(PlayerId.random(), 800),
                new LeaderboardEntry(PlayerId.random(), 700),
                new LeaderboardEntry(PlayerId.random(), 600),
                new LeaderboardEntry(PlayerId.random(), 500),
                new LeaderboardEntry(PlayerId.random(), 400),
                new LeaderboardEntry(PlayerId.random(), 300),
                new LeaderboardEntry(PlayerId.random(), 200),
                new LeaderboardEntry(playerId, 100)
        );

        externalServices.mockLeaderboard(1, 10, top);
        externalServices.mockLeaderboardPlayerPosition(playerId, 10);
        externalServices.mockAllPlayersDisplayName("Unknown");

        // when
        var top1 = leaderboardService.getTop10();
        leaderboardService.updateScore(playerId, 1);
        var top2 = leaderboardService.getTop10();

        // then
        var expectedTop = convert(top, 1);

        assertThat(top1).isEqualTo(expectedTop);
        assertThat(top2).isEqualTo(expectedTop);

        externalServices.verifyGetLeaderboardCalled(1, 10, exactly(2));
    }

    @Test
    void shouldNotUpdateTopLeaderboardCacheIfPlayerNotInTop() {
        // given
        var playerId = PlayerId.random();
        var top = List.of(
                new LeaderboardEntry(PlayerId.random(), 1000),
                new LeaderboardEntry(PlayerId.random(), 900),
                new LeaderboardEntry(PlayerId.random(), 800),
                new LeaderboardEntry(PlayerId.random(), 700),
                new LeaderboardEntry(PlayerId.random(), 600),
                new LeaderboardEntry(PlayerId.random(), 500),
                new LeaderboardEntry(PlayerId.random(), 400),
                new LeaderboardEntry(PlayerId.random(), 300),
                new LeaderboardEntry(PlayerId.random(), 200),
                new LeaderboardEntry(playerId, 100)
        );

        externalServices.mockLeaderboard(1, 10, top);
        externalServices.mockLeaderboardPlayerPosition(playerId, 11);
        externalServices.mockAllPlayersDisplayName("Unknown");

        // when
        var top1 = leaderboardService.getTop10();
        leaderboardService.updateScore(playerId, 1);
        var top2 = leaderboardService.getTop10();

        // then
        var expectedTop = convert(top, 1);

        assertThat(top1).isEqualTo(expectedTop);
        assertThat(top2).isEqualTo(expectedTop);

        externalServices.verifyGetLeaderboardCalled(1, 10, exactly(1));
    }

    @Test
    void shouldCachePlayerLeaderboard() {
        // given
        var playerId = PlayerId.random();
        var board = List.of(
                new LeaderboardEntry(PlayerId.random(), 1000),
                new LeaderboardEntry(PlayerId.random(), 900),
                new LeaderboardEntry(playerId, 800),
                new LeaderboardEntry(PlayerId.random(), 700),
                new LeaderboardEntry(PlayerId.random(), 600)
        );

        externalServices.mockLeaderboardPlayerPosition(playerId, 10);
        externalServices.mockLeaderboard(8, 12, board);
        externalServices.mockAllPlayersDisplayName("Unknown");

        // when
        var board1 = leaderboardService.getPlayerRelated(playerId);
        var board2 = leaderboardService.getPlayerRelated(playerId);

        // then
        var expectedTop = convert(board, 8);

        assertThat(board1).isEqualTo(expectedTop);
        assertThat(board2).isEqualTo(expectedTop);

        externalServices.verifyGetLeaderboardCalled(8, 12, exactly(1));
        externalServices.verifyGetLeaderboardPlayerPositionCalled(playerId, exactly(1));
    }

    @Test
    void shouldRefreshPlayerLeaderboardCacheWhenScoreUpdated() {
        // given
        var playerId = PlayerId.random();
        var board = List.of(
                new LeaderboardEntry(PlayerId.random(), 1000),
                new LeaderboardEntry(PlayerId.random(), 900),
                new LeaderboardEntry(playerId, 800),
                new LeaderboardEntry(PlayerId.random(), 700),
                new LeaderboardEntry(PlayerId.random(), 600)
        );

        externalServices.mockLeaderboardPlayerPosition(playerId, 100);
        externalServices.mockLeaderboard(98, 102, board);
        externalServices.mockAllPlayersDisplayName("Unknown");

        // when
        var board1 = leaderboardService.getPlayerRelated(playerId);
        leaderboardService.updateScore(playerId, 100);
        var board2 = leaderboardService.getPlayerRelated(playerId);

        // then
        var expectedTop = convert(board, 98);

        assertThat(board1).isEqualTo(expectedTop);
        assertThat(board2).isEqualTo(expectedTop);

        externalServices.verifyGetLeaderboardCalled(98, 102, exactly(2));
        externalServices.verifyGetLeaderboardPlayerPositionCalled(playerId, exactly(3));
    }

    private List<LeaderboardFullEntry> convert(List<LeaderboardEntry> board, int startPosition) {
        return IntStream.range(0, board.size())
                .mapToObj(i -> {
                    var entry = board.get(i);
                    return new LeaderboardFullEntry(
                            entry.playerId(),
                            i + startPosition,
                            entry.score(),
                            "Unknown"
                    );
                })
                .toList();
    }

}
