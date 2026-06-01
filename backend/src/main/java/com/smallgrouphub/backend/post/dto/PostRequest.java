package com.smallgrouphub.backend.post.dto;

import com.smallgrouphub.backend.post.PostType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record PostRequest(
        @NotNull Long channelId,
        @NotNull PostType type,
        @NotBlank @Size(max = 120) String title,
        @NotBlank @Size(max = 4000) String body,
        @Size(max = 2048) String url,
        Set<String> tags
) {
}
