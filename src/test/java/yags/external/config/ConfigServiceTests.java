package yags.external.config;

import org.junit.jupiter.api.Test;
import org.mockserver.client.MockServerClient;
import org.mockserver.model.MediaType;
import org.springframework.beans.factory.annotation.Autowired;
import tools.jackson.databind.ObjectMapper;
import yags.IntegrationTest;
import yags.external.config.io.Config;
import yags.external.config.io.LevelConfig;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockserver.model.HttpRequest.request;
import static org.mockserver.model.HttpResponse.response;
import static org.mockserver.verify.VerificationTimes.exactly;

@IntegrationTest
class ConfigServiceTests {

    @Autowired
    ConfigService configService;

    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    MockServerClient mockServer;

    @Test
    void shouldCache() {
        // given
        var config = new Config(List.of(
                new LevelConfig(UUID.randomUUID(), "Level 1", 10),
                new LevelConfig(UUID.randomUUID(), "Level 5", 20)
        ));

        mockServer.when(request().withMethod("GET").withPath("/getConfig"))
                .respond(response()
                        .withContentType(MediaType.APPLICATION_JSON)
                        .withBody(objectMapper.writeValueAsString(config)));

        // when
        var config1 = configService.getConfig();
        var config2 = configService.getConfig();

        // then
        assertThat(config1).isEqualTo(config2);
        mockServer.verify(request().withMethod("GET").withPath("/getConfig"), exactly(1));
    }
}
