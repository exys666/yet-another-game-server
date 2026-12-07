package yags.external.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.web.client.RestClient;

@Configuration
public class ConfigClientConfig {

    @Bean
    @Profile("!test")
    public RestClient configClient(RestClient.Builder restClientBuilder) {
        return restClientBuilder.baseUrl("https://config.external").build();
    }
}
