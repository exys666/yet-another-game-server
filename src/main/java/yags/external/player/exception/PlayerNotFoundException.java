package yags.external.player.exception;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import yags.player.io.PlayerId;

@Getter
@EqualsAndHashCode(callSuper = true)
public class PlayerNotFoundException extends RuntimeException {

    private final PlayerId playerId;

    public PlayerNotFoundException(PlayerId playerId) {
        this.playerId = playerId;
        super("Player (%s) not found".formatted(playerId));
    }
}
