package yags.external.player;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.web.client.RestClient;

@Configuration
public class PlayerProfileClientConfig {

    @Bean
    @Profile("!test")
    public RestClient playerProfileClient(RestClient.Builder restClientBuilder) {
        return restClientBuilder.baseUrl("https://players.external").build();
    }
}
