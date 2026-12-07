package yags.external.player;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import yags.external.player.exception.PlayerNotFoundException;
import yags.player.io.PlayerId;

@Service
public class PlayerProfileService {

    private final RestClient client;

    public PlayerProfileService(@Qualifier("playerProfileClient") RestClient client) {
        this.client = client;
    }

    @Cacheable(value = "players", key = "#id")
    public String getPlayerDisplayName(PlayerId id) {
        try {
            return client.get()
                    .uri("/getPlayerDisplayName/{playerId}", id.value())
                    .retrieve()
                    .body(String.class);
        } catch (HttpClientErrorException ex) {
            if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new PlayerNotFoundException(id);
            }
            throw ex;
        }
    }

}
