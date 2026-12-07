package yags.external.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import yags.external.config.io.Config;

@Service
public class ConfigService {

    private final RestClient client;

    public ConfigService(@Qualifier("configClient") RestClient client) {
        this.client = client;
    }

    @Cacheable(value = "config")
    public Config getConfig() {
        return client.get()
                .uri("/getConfig")
                .retrieve()
                .body(Config.class);
    }
}
