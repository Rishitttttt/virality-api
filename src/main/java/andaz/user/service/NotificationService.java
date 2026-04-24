package andaz.user.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final StringRedisTemplate redis;

    public void notifyUser(Long userId, String message) {
        String cooldownKey = "notif_cooldown:user_" + userId;
        String pendingKey  = "user:" + userId + ":pending_notifs";

        if (Boolean.TRUE.equals(redis.hasKey(cooldownKey))) {
            redis.opsForList().rightPush(pendingKey, message);
        } else {
            log.info("Push Notification Sent to User {}: {}", userId, message);
            redis.opsForValue().set(cooldownKey, "1", Duration.ofMinutes(15));
        }
    }
}
