package com.smarthomerentalplatform.service.helper;

import com.smarthomerentalplatform.repository.RevokedTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Component
@RequiredArgsConstructor
@Slf4j
public class RevokedTokenCleanupJobHelper {

    private static final String CLEANUP_LOCK_NAME = "smarthomerental.revoked-token-cleanup";

    private final RevokedTokenRepository revokedTokenRepository;

    @Scheduled(fixedDelayString = "${app.jobs.revoked-token-cleanup.fixed-delay}")
    @Transactional
    public void deleteExpiredTokens() {
        Integer lockAcquired = revokedTokenRepository.tryAcquireLock(CLEANUP_LOCK_NAME);
        if (!Integer.valueOf(1).equals(lockAcquired)) {
            log.debug("Skipped revoked token cleanup because another instance owns the lock");
            return;
        }
        try {
            long deletedCount = revokedTokenRepository.deleteByExpiresAtBefore(Instant.now());
            log.info("Deleted {} expired revoked tokens", deletedCount);
        } finally {
            revokedTokenRepository.releaseLock(CLEANUP_LOCK_NAME);
        }
    }
}
