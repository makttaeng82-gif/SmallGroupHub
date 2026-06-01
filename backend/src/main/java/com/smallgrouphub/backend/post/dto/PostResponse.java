package com.smallgrouphub.backend.post.dto;

import com.smallgrouphub.backend.comment.CommentResponse;
import com.smallgrouphub.backend.post.Post;
import com.smallgrouphub.backend.post.PostType;

import java.time.Instant;
import java.util.List;
import java.util.Set;

public record PostResponse(
        Long id,
        Long channelId,
        String channelName,
        Long authorId,
        String authorName,
        PostType type,
        String title,
        String body,
        String url,
        Set<String> tags,
        boolean pinned,
        Instant createdAt,
        Instant updatedAt,
        List<CommentResponse> comments
) {
    public static PostResponse from(Post post, List<CommentResponse> comments) {
        return new PostResponse(
                post.getId(),
                post.getChannel().getId(),
                post.getChannel().getName(),
                post.getAuthor().getId(),
                post.getAuthor().getDisplayName(),
                post.getType(),
                post.getTitle(),
                post.getBody(),
                post.getUrl(),
                post.getTags(),
                post.isPinned(),
                post.getCreatedAt(),
                post.getUpdatedAt(),
                comments
        );
    }
}
