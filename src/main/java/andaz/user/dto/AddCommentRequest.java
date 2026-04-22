package andaz.user.dto;

import lombok.Data;

@Data
public class AddCommentRequest {
    private Long authorId;
    private String authorType; // USER or BOT
    private String content;
    private int depthLevel;
}
