package andaz.user.controller;

import andaz.user.dto.AddCommentRequest;
import andaz.user.dto.CreatePostRequest;
import andaz.user.dto.LikeRequest;
import andaz.user.entity.comment;
import andaz.user.entity.post;
import andaz.user.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public post createPost(@RequestBody CreatePostRequest req) {
        return postService.createPost(req);
    }

    @PostMapping("/{postId}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    public comment addComment(@PathVariable Long postId, @RequestBody AddCommentRequest req) {
        return postService.addComment(postId, req);
    }

    @PostMapping("/{postId}/like")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void likePost(@PathVariable Long postId, @RequestBody LikeRequest req) {
        postService.likePost(postId, req);
    }
}
