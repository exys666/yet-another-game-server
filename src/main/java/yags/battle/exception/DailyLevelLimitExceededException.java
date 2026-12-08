package yags.battle.exception;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import yags.external.config.io.LevelId;
import yags.player.io.PlayerId;

@Getter
@EqualsAndHashCode(callSuper = true)
public class DailyLevelLimitExceededException extends RuntimeException {

    private final PlayerId playerId;
    private final LevelId levelId;

    public DailyLevelLimitExceededException(PlayerId playerId, LevelId levelId) {
        this.playerId = playerId;
        this.levelId = levelId;
        super("Player (%s) exceed daily level (%s) limit".formatted(playerId, levelId));
    }
}
