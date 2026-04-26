package com.blog.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CommentDTO {
    private Long id;
    private Long articleId;
    private String articleTitle;
    private String nickname;
    private String content;
    private Boolean approved;
    private LocalDateTime createdAt;
}
