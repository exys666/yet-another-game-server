package yags.battle;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import yags.IntegrationTest;
import yags.external.config.io.LevelId;
import yags.player.io.PlayerId;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@IntegrationTest
class BattleRepositoryTests {

    @Autowired
    BattleRepository repository;

    @Test
    void shouldCreateBattle() {
        // given
        var playerId = PlayerId.random();
        var levelId = LevelId.random();
        var date = LocalDate.now();

        // when
        var result = repository.startBattle(playerId, levelId, date, 10);

        // then
        assertThat(result).isNotEmpty();
    }

    @Test
    void shouldOverrideBattle() {
        // given
        var playerId = PlayerId.random();
        var levelId = LevelId.random();
        var date = LocalDate.now();

        // when
        var result1 = repository.startBattle(playerId, levelId, date, 10);
        var result2 = repository.startBattle(playerId, levelId, date, 10);

        // then
        assertThat(result2).isNotEqualTo(result1);
    }

    @Test
    void shouldReturnEmptyIfDailyLimitExceeded() {
        // given
        var playerId = PlayerId.random();
        var levelId = LevelId.random();
        var date = LocalDate.now();

        // when
        var result1 = repository.startBattle(playerId, levelId, date, 2);
        var result2 = repository.startBattle(playerId, levelId, date, 2);
        var result3 = repository.startBattle(playerId, levelId, date, 2);

        // then
        assertThat(result1).isNotEmpty();
        assertThat(result2).isNotEmpty();
        assertThat(result3).isEmpty();
    }

    @Test
    void shouldCountLimitForEachLevelSeparately() {
        // given
        var playerId = PlayerId.random();
        var levelId1 = LevelId.random();
        var levelId2 = LevelId.random();
        var date = LocalDate.now();

        // when
        var result1 = repository.startBattle(playerId, levelId1, date, 2);
        var result2 = repository.startBattle(playerId, levelId1, date, 2);
        var result3 = repository.startBattle(playerId, levelId2, date, 2);

        // then
        assertThat(result1).isNotEmpty();
        assertThat(result2).isNotEmpty();
        assertThat(result3).isNotEmpty();
    }

    @Test
    void shouldCountLimitForEachDateSeparately() {
        // given
        var playerId = PlayerId.random();
        var levelId = LevelId.random();
        var date1 = LocalDate.now();
        var date2 = LocalDate.now().minusDays(1);

        // when
        var result1 = repository.startBattle(playerId, levelId, date1, 2);
        var result2 = repository.startBattle(playerId, levelId, date1, 2);
        var result3 = repository.startBattle(playerId, levelId, date2, 2);

        // then
        assertThat(result1).isNotEmpty();
        assertThat(result2).isNotEmpty();
        assertThat(result3).isNotEmpty();
    }


}
