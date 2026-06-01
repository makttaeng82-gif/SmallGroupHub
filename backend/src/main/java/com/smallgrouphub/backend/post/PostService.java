package com.smallgrouphub.backend.post;

import com.smallgrouphub.backend.channel.Channel;
import com.smallgrouphub.backend.channel.ChannelRepository;
import com.smallgrouphub.backend.comment.CommentRepository;
import com.smallgrouphub.backend.comment.CommentResponse;
import com.smallgrouphub.backend.common.ApiException;
import com.smallgrouphub.backend.member.Member;
import com.smallgrouphub.backend.member.Role;
import com.smallgrouphub.backend.post.dto.PostRequest;
import com.smallgrouphub.backend.post.dto.PostResponse;
import com.smallgrouphub.backend.post.dto.PostUpdateRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class PostService {
    private final PostRepository postRepository;
    private final ChannelRepository channelRepository;
    private final CommentRepository commentRepository;

    public PostService(PostRepository postRepository, ChannelRepository channelRepository, CommentRepository commentRepository) {
        this.postRepository = postRepository;
        this.channelRepository = channelRepository;
        this.commentRepository = commentRepository;
    }

    @Transactional(readOnly = true)
    public List<PostResponse> search(Long channelId, String tag, String q) {
        // 검색 전에 태그와 검색어를 정리합니다.
        // 빈 문자열을 null로 바꾸면 Repository 쿼리에서 조건을 쉽게 무시할 수 있습니다.
        String normalizedTag = tag == null || tag.isBlank() ? null : normalizeTag(tag);
        String normalizedQuery = q == null || q.isBlank() ? null : q.trim();
        return postRepository.search(channelId, normalizedTag, normalizedQuery).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public PostResponse create(Member author, PostRequest request) {
        // 게시글은 반드시 존재하는 채널에만 작성할 수 있습니다.
        Channel channel = channelRepository.findById(request.channelId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "채널을 찾을 수 없습니다."));
        Post post = postRepository.save(new Post(
                channel,
                author,
                request.type(),
                request.title().trim(),
                request.body().trim(),
                validateUrl(request.url()),
                normalizeTags(request.tags())
        ));
        return toResponse(post);
    }

    @Transactional
    public PostResponse update(Member requester, long postId, PostUpdateRequest request) {
        Post post = getLivePost(postId);
        // 수정은 작성자 본인 또는 관리자만 허용합니다.
        requireOwnerOrAdmin(requester, post);
        if (request.type() != null) {
            post.setType(request.type());
        }
        if (request.title() != null && !request.title().isBlank()) {
            post.setTitle(request.title().trim());
        }
        if (request.body() != null && !request.body().isBlank()) {
            post.setBody(request.body().trim());
        }
        if (request.url() != null) {
            post.setUrl(validateUrl(request.url()));
        }
        if (request.tags() != null) {
            post.setTags(normalizeTags(request.tags()));
        }
        if (request.pinned() != null) {
            post.setPinned(request.pinned());
        }
        return toResponse(post);
    }

    @Transactional
    public void delete(Member requester, long postId) {
        Post post = getLivePost(postId);
        requireOwnerOrAdmin(requester, post);
        // 실제 delete 쿼리를 실행하지 않고 deletedAt만 기록합니다.
        post.softDelete();
    }

    @Transactional(readOnly = true)
    public Post getLivePost(long id) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "게시글을 찾을 수 없습니다."));
        if (post.getDeletedAt() != null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "게시글을 찾을 수 없습니다.");
        }
        return post;
    }

    public PostResponse toResponse(Post post) {
        // 프론트가 한 번의 응답으로 피드와 댓글을 그릴 수 있도록 댓글도 같이 담습니다.
        List<CommentResponse> comments = commentRepository.findByPostIdOrderByCreatedAtAsc(post.getId()).stream()
                .map(CommentResponse::from)
                .toList();
        return PostResponse.from(post, comments);
    }

    private void requireOwnerOrAdmin(Member requester, Post post) {
        if (requester.getRole() != Role.ADMIN && !post.getAuthor().getId().equals(requester.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "작성자 또는 관리자만 가능합니다.");
        }
    }

    private String validateUrl(String url) {
        if (url == null || url.isBlank()) {
            return null;
        }
        try {
            // 정규식보다 URI 파서를 쓰는 편이 URL 검증에서 실수가 적습니다.
            URI uri = URI.create(url.trim());
            String scheme = uri.getScheme();
            if (!"http".equalsIgnoreCase(scheme) && !"https".equalsIgnoreCase(scheme)) {
                throw new IllegalArgumentException();
            }
            if (uri.getHost() == null || uri.getHost().isBlank()) {
                throw new IllegalArgumentException();
            }
            return uri.toString();
        } catch (Exception exception) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "URL은 http 또는 https 주소만 허용됩니다.");
        }
    }

    private Set<String> normalizeTags(Set<String> tags) {
        Set<String> normalized = new LinkedHashSet<>();
        if (tags == null) {
            return normalized;
        }
        for (String tag : tags) {
            if (tag != null && !tag.isBlank()) {
                // LinkedHashSet을 쓰면 중복 태그가 제거되고 입력 순서도 유지됩니다.
                normalized.add(normalizeTag(tag));
            }
        }
        return normalized;
    }

    private String normalizeTag(String tag) {
        return tag.replace("#", "").trim().toLowerCase(Locale.ROOT);
    }
}
