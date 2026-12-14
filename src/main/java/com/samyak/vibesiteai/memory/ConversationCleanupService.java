
package com.samyak.vibesiteai.memory;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class ConversationCleanupService {

    private final ConversationMemoryService conversationMemoryService;

    @Scheduled(fixedRate = 300000)
    public void cleanupInactiveConversations() {

        Instant expiryTime = Instant.now().minus(30, ChronoUnit.MINUTES);

        int removedCount =
                conversationMemoryService.cleanupInactiveConversations(expiryTime);

        if (removedCount > 0) {
            log.info("Removed {} inactive conversations", removedCount);
        }
    }
}
