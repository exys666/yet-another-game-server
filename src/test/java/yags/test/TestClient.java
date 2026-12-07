package yags.test;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.http.ResponseEntity;

@RequiredArgsConstructor
public class TestClient {

    private final TestRestTemplate restTemplate;

    public ResponseEntity<?> getPlayer(String playerId) {
        return restTemplate.getForEntity("/getPlayer/{playerId}", Void.class, playerId);
    }
}
