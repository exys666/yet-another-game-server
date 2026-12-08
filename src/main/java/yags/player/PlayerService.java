package yags.player;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import yags.battle.BattleService;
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
    private final LeaderboardService leaderboardService;
    private final BattleService battleService;

    public Player gerPlayer(PlayerId id) {
        var displayName = playerProfileService.getPlayerDisplayName(id);
        var news = newsService.getLatest();

        var playerBoard = leaderboardService.getPlayerRelated(id);
        var leaderboard = leaderboardService.getTop10();

        var levels = battleService.getLevelsSummary(id);

        return new Player(
                id,
                displayName,
                news,
                new PlayerLeaderboard(
                        playerBoard,
                        leaderboard
                ),
                levels
        );
    }
}
