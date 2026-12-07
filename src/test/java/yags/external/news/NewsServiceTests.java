package yags.external.news;

import org.junit.jupiter.api.Test;
import org.mockserver.client.MockServerClient;
import org.mockserver.model.MediaType;
import org.springframework.beans.factory.annotation.Autowired;
import tools.jackson.databind.ObjectMapper;
import yags.IntegrationTest;
import yags.external.news.io.News;
import yags.external.news.io.Type;

import java.time.Instant;
import java.util.List;

import static java.time.temporal.ChronoUnit.HOURS;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockserver.model.HttpRequest.request;
import static org.mockserver.model.HttpResponse.response;
import static org.mockserver.verify.VerificationTimes.exactly;

@IntegrationTest
class NewsServiceTests {

    @Autowired
    NewsService newsService;

    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    MockServerClient mockServer;

    @Test
    void shouldCache() {
        // given
        var news = List.of(
                new News(Instant.now().minus(1, HOURS), Type.SERVICE_ANNOUNCEMENT, "MSG_1"),
                new News(Instant.now().minus(2, HOURS), Type.PROMOTION, "MSG_2"),
                new News(Instant.now().minus(3, HOURS), Type.TOURNAMENT, "MSG_3"),
                new News(Instant.now().minus(4, HOURS), Type.SERVICE_ANNOUNCEMENT, "MSG_4"),
                new News(Instant.now().minus(5, HOURS), Type.PROMOTION, "MSG_5")
        );

        mockServer.when(request().withMethod("GET").withPath("/getNews/5"))
                .respond(response()
                        .withContentType(MediaType.APPLICATION_JSON)
                        .withBody(objectMapper.writeValueAsString(news)));

        // when
        var news1 = newsService.getLatest();
        var news2 = newsService.getLatest();

        // then
        assertThat(news1).isEqualTo(news2);
        mockServer.verify(request().withMethod("GET").withPath("/getNews/5"), exactly(1));
    }
}
