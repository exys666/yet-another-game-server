package yags.external.leaderboard;

import lombok.RequiredArgsConstructor;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import yags.external.leaderboard.io.LeaderboardEntry;
import yags.external.leaderboard.io.LeaderboardFullEntry;
import yags.external.player.PlayerProfileService;
import yags.player.io.PlayerId;

import java.util.List;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
public class LeaderboardService {

    private final LeaderboardClient client;
    private final PlayerProfileService playerProfileService;
    private final CacheManager cacheManager;

    @Cacheable("leaderboard")
    public List<LeaderboardFullEntry> getTop10() {
        var board = client.getLeaderboard(1, 10);
        return convert(board, 1);
    }

    @Cacheable(value = "player_leaderboard", key = "#playerId")
    public List<LeaderboardFullEntry> getPlayerRelated(PlayerId playerId) {
        var position = client.getLeaderboardPosition(playerId);

        var start = Math.max(position - 2, 1);
        var end = position + 2;

        var board = client.getLeaderboard(start, end);
        return convert(board, start);
    }

    @CacheEvict(value = "player_leaderboard", key = "#playerId")
    public int updateScore(PlayerId playerId, int score) {
        client.updateLeaderboardScore(playerId, score);
        var position =  client.getLeaderboardPosition(playerId);

        if (position <= 10) {
            cacheManager.getCache("leaderboard").clear();
        }

        return position;
    }

    private List<LeaderboardFullEntry> convert(List<LeaderboardEntry> board, int startPosition) {
        return IntStream.range(0, board.size())
                .mapToObj(i -> {
                    var entry = board.get(i);
                    return new LeaderboardFullEntry(
                            entry.playerId(),
                            i + startPosition,
                            entry.score(),
                            playerProfileService.getPlayerDisplayName(entry.playerId())
                    );
                })
                .toList();
    }


}
