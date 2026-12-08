package yags.player;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import yags.external.config.ConfigService;
import yags.external.leaderboard.LeaderboardService;
import yags.external.news.NewsService;
import yags.external.player.PlayerProfileService;
import yags.player.io.Player;
import yags.player.io.PlayerId;
import yags.player.io.PlayerLeaderboard;

@Service
@RequiredArgsConstructor
public class PlayerService {

    private final PlayerProfileService playerProfileService;
    private final NewsService newsService;
    private final ConfigService configService;
    private final LeaderboardService leaderboardService;

    public Player gerPlayer(PlayerId id) {
        var displayName = playerProfileService.getPlayerDisplayName(id);
        var news = newsService.getLatest();
        var config = configService.getConfig();

        return new Player(
                id,
                displayName,
                news,
                new PlayerLeaderboard(
                        leaderboardService.getPlayerRelated(id),
                        leaderboardService.getTop10()
                )
        );
    }
}
