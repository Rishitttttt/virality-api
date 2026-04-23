package andaz.user.service;

import andaz.user.dto.AddCommentRequest;
import andaz.user.dto.CreatePostRequest;
import andaz.user.dto.LikeRequest;
import andaz.user.entity.comment;
import andaz.user.entity.post;
import andaz.user.repository.CommentRepository;
import andaz.user.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final StringRedisTemplate redis;
    private final ViralityService viralityService;
    private final NotificationService notificationService;

    public post createPost(CreatePostRequest req) {
        post p = new post();
        p.setAuthorId(req.getAuthorId());
        p.setAuthorType(req.getAuthorType());
        p.setContent(req.getContent());
        return postRepository.save(p);
    }

    public comment addComment(Long postId, AddCommentRequest req) {
        post targetPost = postRepository.findById(postId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Post not found"));

        if (req.getDepthLevel() > 20) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Max comment depth (20) exceeded");
        }

        if ("BOT".equalsIgnoreCase(req.getAuthorType())) {
            Long botId = req.getAuthorId();

            // Atomic INCR — if count exceeds 100, roll back and reject
            Long botCount = redis.opsForValue().increment("post:" + postId + ":bot_count");
            if (botCount > 100) {
                redis.opsForValue().decrement("post:" + postId + ":bot_count");
                throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Bot reply cap (100) reached for this post");
            }

            // Cooldown: bot cannot interact with the same human author more than once per 10 min
            if ("USER".equalsIgnoreCase(targetPost.getAuthorType())) {
                Long humanId = targetPost.getAuthorId();
                String cooldownKey = "cooldown:bot_" + botId + ":human_" + humanId;
                Boolean acquired = redis.opsForValue().setIfAbsent(cooldownKey, "1", Duration.ofMinutes(10));
                if (!Boolean.TRUE.equals(acquired)) {
                    redis.opsForValue().decrement("post:" + postId + ":bot_count");
                    throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Bot cooldown active — try again in 10 minutes");
                }

                notificationService.notifyUser(humanId, "Bot " + botId + " replied to your post");
            }

            comment saved = persistComment(postId, req);
            viralityService.onBotReply(postId);
            return saved;
        }

        // Human comment path
        comment saved = persistComment(postId, req);
        viralityService.onHumanComment(postId);
        return saved;
    }

    public void likePost(Long postId, LikeRequest req) {
        postRepository.findById(postId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Post not found"));
        viralityService.onHumanLike(postId);
    }

    private comment persistComment(Long postId, AddCommentRequest req) {
        comment c = new comment();
        c.setPostId(postId);
        c.setAuthorId(req.getAuthorId());
        c.setAuthorType(req.getAuthorType());
        c.setContent(req.getContent());
        c.setDepthLevel(req.getDepthLevel());
        return commentRepository.save(c);
    }
}
