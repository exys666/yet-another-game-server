package yags.battle.exception;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import yags.battle.io.BattleId;

@Getter
@EqualsAndHashCode(callSuper = true)
public class BattleNotFoundException extends RuntimeException {

    private final BattleId battleId;

    public BattleNotFoundException(BattleId battleId) {
        this.battleId = battleId;
        super("Battle (%s) not found".formatted(battleId));
    }
}
