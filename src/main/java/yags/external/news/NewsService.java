package yags.external.news;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import yags.external.news.io.News;

import java.util.List;

@Service
public class NewsService {

    private final RestClient client;

    public NewsService(@Qualifier("newsClient") RestClient client) {
        this.client = client;
    }

    @Cacheable("news")
    public List<News> getLatest() {
        return client.get()
                .uri("/getNews/5")
                .retrieve()
                .body(new ParameterizedTypeReference<List<News>>() {
                });
    }
}
