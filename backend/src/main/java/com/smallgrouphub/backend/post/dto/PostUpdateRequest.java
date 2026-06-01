package com.smallgrouphub.backend.post.dto;

import com.smallgrouphub.backend.post.PostType;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record PostUpdateRequest(
        PostType type,
        @Size(max = 120) String title,
        @Size(max = 4000) String body,
        @Size(max = 2048) String url,
        Set<String> tags,
        Boolean pinned
) {
}
