package yags;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import yags.battle.BattleRepository;

@Component
@RequiredArgsConstructor
public class DailyLimitCleanupScheduler {

    private final BattleRepository repository;

    @Scheduled(cron = "0 0 3 * * *")
    public void cleanup() {
        repository.cleanUpOldDailyLimits();
    }
}
