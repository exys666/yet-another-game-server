package yags.external.news;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class NewsClientConfig {

    @Bean
    @Qualifier("newsClient")
    public RestClient configClient(RestClient.Builder restClientBuilder) {
        return restClientBuilder.baseUrl("https://news.external").build();
    }
}
