package yags.external.news;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import yags.IntegrationTest;
import yags.external.news.io.News;
import yags.external.news.io.Type;
import yags.test.ExternalServices;

import java.time.Instant;
import java.util.List;

import static java.time.temporal.ChronoUnit.HOURS;
import static org.assertj.core.api.Assertions.assertThat;

@IntegrationTest
class NewsServiceTests {

    @Autowired
    NewsService newsService;

    @Autowired
    ExternalServices externalServices;

    @Autowired
    CacheManager cacheManager;

    @BeforeEach
    void cleanUpCache() {
        cacheManager.resetCaches();
    }

    @AfterEach
    void cleanUp() {
        externalServices.reset();
    }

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

        externalServices.mockNews(news);

        // when
        var news1 = newsService.getLatest();
        var news2 = newsService.getLatest();

        // then
        assertThat(news1).isEqualTo(news2);
        externalServices.verifyGetNewsCalledOnce();
    }
}
