package com.smallgrouphub.backend.comment;

import java.time.Instant;

public record CommentResponse(
        Long id,
        Long authorId,
        String authorName,
        String body,
        Instant createdAt
) {
    public static CommentResponse from(PostComment comment) {
        return new CommentResponse(
                comment.getId(),
                comment.getAuthor().getId(),
                comment.getAuthor().getDisplayName(),
                comment.getBody(),
                comment.getCreatedAt()
        );
    }
}
