package yags.web;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import yags.common.io.ErrorMessage;
import yags.external.player.exception.PlayerNotFoundException;
import yags.player.PlayerService;
import yags.player.io.Player;
import yags.player.io.PlayerId;

@RestController
@RequiredArgsConstructor
public class PlayerController {

    private final PlayerService playerService;

    @GetMapping("/getPlayer/{playerId}")
    public Player getPlayer(@PathVariable PlayerId playerId) {
        return playerService.gerPlayer(playerId);
    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(PlayerNotFoundException.class)
    public ErrorMessage handle(PlayerNotFoundException ex) {
        return new ErrorMessage(ex.getMessage());
    }
}
