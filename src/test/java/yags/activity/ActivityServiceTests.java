package yags.activity;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import yags.IntegrationTest;
import yags.player.io.PlayerId;

import static org.assertj.core.api.Assertions.assertThat;

@IntegrationTest
class ActivityServiceTests {

    @Autowired
    ActivityService activityService;

    @Test
    void shouldReturnEmpty() {
        // given
        var playerId = PlayerId.random();

        // when
        var result = activityService.getLatestActivity(playerId);

        // then
        assertThat(result).isEmpty();
    }

    @Test
    void shouldReturnLast() {
        // given
        var playerId = PlayerId.random();
        activityService.recordActivity(playerId);

        // when
        var result = activityService.getLatestActivity(playerId);

        // then
        assertThat(result).isNotEmpty();
    }

    @Test
    void shouldOverride() {
        // given
        var playerId = PlayerId.random();

        activityService.recordActivity(playerId);
        var result1 = activityService.getLatestActivity(playerId);

        // when
        activityService.recordActivity(playerId);
        var result2 = activityService.getLatestActivity(playerId);

        // then
        assertThat(result2.get()).isAfter(result1.get());
    }
}
