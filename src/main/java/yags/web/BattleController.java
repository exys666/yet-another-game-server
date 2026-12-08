package yags.web;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import yags.battle.BattleService;
import yags.battle.exception.DailyLevelLimitExceededException;
import yags.battle.exception.LevelNotFoundException;
import yags.battle.io.Battle;
import yags.common.io.ErrorMessage;
import yags.external.config.io.LevelId;
import yags.player.io.PlayerId;

@RestController
@RequiredArgsConstructor
public class BattleController {

    private final BattleService battleService;

    @PutMapping("/startBattle/{playerId}/levelId/{levelId}")
    public Battle startBattle(
            @PathVariable PlayerId playerId,
            @PathVariable LevelId levelId
    ) {
        var id = battleService.startBattle(playerId, levelId);
        return new Battle(id);
    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(LevelNotFoundException.class)
    public ErrorMessage handle(LevelNotFoundException ex) {
        return new ErrorMessage(ex.getMessage());
    }

    @ResponseStatus(HttpStatus.PRECONDITION_FAILED)
    @ExceptionHandler(DailyLevelLimitExceededException.class)
    public ErrorMessage handle(DailyLevelLimitExceededException ex) {
        return new ErrorMessage(ex.getMessage());
    }
}
