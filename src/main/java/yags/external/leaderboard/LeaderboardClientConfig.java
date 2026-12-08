package yags.external.leaderboard;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.web.client.RestClient;

@Configuration
public class LeaderboardClientConfig {

    @Bean
    @Profile("!test")
    public RestClient leaderboardRestClient(RestClient.Builder restClientBuilder) {
        return restClientBuilder.baseUrl("https://leaderbaord.external").build();
    }
}
