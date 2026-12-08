package yags.battle;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import yags.activity.ActivityService;
import yags.battle.exception.BattleNotFoundException;
import yags.battle.exception.DailyLevelLimitExceededException;
import yags.battle.exception.LevelNotFoundException;
import yags.battle.io.BattleId;
import yags.battle.io.LevelFullSummary;
import yags.battle.io.LevelSummary;
import yags.external.config.ConfigService;
import yags.external.config.io.LevelId;
import yags.player.io.PlayerId;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BattleService {

    private final BattleRepository battleRepository;
    private final ConfigService configService;
    private final ActivityService activityService;

    @Transactional
    public BattleId startBattle(PlayerId playerId, LevelId levelId) {
        var config = configService.getConfig();
        var level = config.findLevel(levelId).orElseThrow(() -> new LevelNotFoundException(levelId));

        var id = battleRepository.startBattle(playerId, levelId, LocalDate.now(), level.maxAttempts())
                .orElseThrow(() -> new DailyLevelLimitExceededException(playerId, levelId));

        activityService.recordActivity(playerId);

        return id;
    }

    @Transactional
    public void completeBattle(PlayerId playerId, BattleId battleId) {
        var found = battleRepository.findBattle(playerId, battleId)
                .orElseThrow(() -> new BattleNotFoundException(battleId));
        battleRepository.endBattle(playerId, found);
        activityService.recordActivity(playerId);
    }

    @Transactional
    public List<LevelFullSummary> getLevelsSummary(PlayerId playerId) {
        var config = configService.getConfig();

        var counters = battleRepository.getLevelsSummary(playerId).stream()
                .collect(Collectors.toMap(LevelSummary::id, LevelSummary::playCount));

        return config.levels().stream()
                .map(l -> new LevelFullSummary(
                        l.id(),
                        l.name(),
                        counters.getOrDefault(l.id(), 0)
                ))
                .toList();
    }
}
