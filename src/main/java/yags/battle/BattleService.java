package yags.battle;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import yags.battle.exception.BattleNotFoundException;
import yags.battle.exception.DailyLevelLimitExceededException;
import yags.battle.exception.LevelNotFoundException;
import yags.battle.io.BattleId;
import yags.external.config.ConfigService;
import yags.external.config.io.LevelId;
import yags.player.io.PlayerId;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class BattleService {

    private final BattleRepository battleRepository;
    private final ConfigService configService;

    @Transactional
    public BattleId startBattle(PlayerId playerId, LevelId levelId) {
        var config = configService.getConfig();
        var level = config.findLevel(levelId).orElseThrow(() -> new LevelNotFoundException(levelId));

        return battleRepository.startBattle(playerId, levelId, LocalDate.now(), level.maxAttempts())
                .orElseThrow(() -> new DailyLevelLimitExceededException(playerId, levelId));
    }

    @Transactional
    public void completeBattle(PlayerId playerId, BattleId battleId) {
        var found = battleRepository.findBattle(playerId, battleId)
                .orElseThrow(() -> new BattleNotFoundException(battleId));
        battleRepository.endBattle(playerId, found);
    }
}
