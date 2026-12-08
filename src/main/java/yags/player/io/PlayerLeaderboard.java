package yags.player.io;

import yags.external.leaderboard.io.LeaderboardFullEntry;

import java.util.List;

public record PlayerLeaderboard(
        List<LeaderboardFullEntry> player,
        List<LeaderboardFullEntry> top
) {
}
