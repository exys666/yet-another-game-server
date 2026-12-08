package yags.player;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import yags.activity.ActivityService;
import yags.battle.BattleService;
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
    private final ActivityService activityService;

    @Transactional
    public Player gerPlayer(PlayerId id) {
        var displayName = playerProfileService.getPlayerDisplayName(id);
        var news = newsService.getLatest();

        var playerBoard = leaderboardService.getPlayerRelated(id);
        var leaderboard = leaderboardService.getTop10();

        var levels = battleService.getLevelsSummary(id);

        var activity = activityService.getLatestActivity(id);
        activityService.recordActivity(id);

        return new Player(
                id,
                displayName,
                news,
                new PlayerLeaderboard(
                        playerBoard,
                        leaderboard
                ),
                levels,
                activity.orElse(null)
        );
    }
}
