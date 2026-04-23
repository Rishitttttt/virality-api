package andaz.user.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ViralityService {

    private final StringRedisTemplate redis;

    public void onBotReply(Long postId) {
        redis.opsForValue().increment("post:" + postId + ":virality_score", 1);
    }

    public void onHumanLike(Long postId) {
        redis.opsForValue().increment("post:" + postId + ":virality_score", 20);
    }

    public void onHumanComment(Long postId) {
        redis.opsForValue().increment("post:" + postId + ":virality_score", 50);
    }
}
