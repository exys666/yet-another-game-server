package yags.web;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PlayerController {

    @GetMapping("/getPlayer/{playerId}")
    public ResponseEntity<?> getPlayer(@PathVariable String playerId) {
        return ResponseEntity.ok().build();
    }
}
