package yags.battle.exception;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import yags.external.config.io.LevelId;

@Getter
@EqualsAndHashCode(callSuper = true)
public class LevelNotFoundException extends RuntimeException {

    private final LevelId levelId;

    public LevelNotFoundException(LevelId levelId) {
        this.levelId = levelId;
        super("Level (%s) not found".formatted(levelId));
    }
}
