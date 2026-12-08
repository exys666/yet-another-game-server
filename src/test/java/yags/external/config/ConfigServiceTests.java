package yags.external.config;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import yags.IntegrationTest;
import yags.external.config.io.Config;
import yags.external.config.io.LevelConfig;
import yags.external.config.io.LevelId;
import yags.test.ExternalServices;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@IntegrationTest
class ConfigServiceTests {

    @Autowired
    ConfigService configService;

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
        var levels = List.of(
                new LevelConfig(LevelId.random(), "Level 1", 10),
                new LevelConfig(LevelId.random(), "Level 5", 20)
        );

        externalServices.mockConfig(levels);

        // when
        var config1 = configService.getConfig();
        var config2 = configService.getConfig();

        // then
        assertThat(config1).isEqualTo(new Config(levels));
        assertThat(config2).isEqualTo(new Config(levels));

        externalServices.verifyGeConfigCalledOnce();
    }
}
