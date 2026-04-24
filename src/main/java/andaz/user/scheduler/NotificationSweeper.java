package andaz.user.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationSweeper {

    private final StringRedisTemplate redis;

    @Scheduled(fixedRate = 300_000) // every 5 minutes
    public void sweep() {
        Set<String> keys = redis.keys("user:*:pending_notifs");
        if (keys == null || keys.isEmpty()) return;

        for (String key : keys) {
            List<String> messages = redis.opsForList().range(key, 0, -1);
            if (messages == null || messages.isEmpty()) continue;

            redis.delete(key);

            String userId = key.split(":")[1];
            String first  = messages.get(0);
            int others    = messages.size() - 1;

            String summary = others > 0
                    ? first + " and " + others + " others interacted with your posts."
                    : first;

            log.info("Summarized Push Notification for user {}: {}", userId, summary);
        }
    }
}
