package yags.external.news;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.web.client.RestClient;

@Configuration
public class NewsClientConfig {

    @Bean
    @Profile("!test")
    public RestClient newsClient(RestClient.Builder restClientBuilder) {
        return restClientBuilder.baseUrl("https://news.external").build();
    }
}
