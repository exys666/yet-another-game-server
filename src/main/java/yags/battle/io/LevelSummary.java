package yags.battle.io;

import yags.external.config.io.LevelId;

public record LevelSummary(
        LevelId id,
        int playCount
) {
}
