package yags.test;

import org.mockserver.client.MockServerClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.web.client.RestClient;
import org.testcontainers.mockserver.MockServerContainer;
import org.testcontainers.utility.DockerImageName;

@Configuration
public class MockServerConfig {

    @Bean
    public MockServerContainer mockServerContainer() {
        var container = new MockServerContainer(DockerImageName.parse("mockserver/mockserver"));
        container.start();
        return container;
    }

    @Bean
    public MockServerClient mockServerClient(MockServerContainer mockServerContainer) {
        return new MockServerClient(mockServerContainer.getHost(), mockServerContainer.getServerPort());
    }

    @Bean
    @Primary
    public RestClient configClient(RestClient.Builder restClientBuilder, MockServerContainer mockServerContainer) {
        return restClientBuilder.baseUrl(mockServerContainer.getEndpoint()).build();
    }

    @Bean
    @Primary
    public RestClient newsClient(RestClient.Builder restClientBuilder, MockServerContainer mockServerContainer) {
        return restClientBuilder.baseUrl(mockServerContainer.getEndpoint()).build();
    }

    @Bean
    @Primary
    public RestClient playerProfileClient(RestClient.Builder restClientBuilder, MockServerContainer mockServerContainer) {
        return restClientBuilder.baseUrl(mockServerContainer.getEndpoint()).build();
    }

    @Bean
    @Primary
    public RestClient leaderboardRestClient(RestClient.Builder restClientBuilder, MockServerContainer mockServerContainer) {
        return restClientBuilder.baseUrl(mockServerContainer.getEndpoint()).build();
    }
}
