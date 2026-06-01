package com.smallgrouphub.backend.post;

import com.smallgrouphub.backend.member.AuthService;
import com.smallgrouphub.backend.member.Member;
import com.smallgrouphub.backend.post.dto.PostRequest;
import com.smallgrouphub.backend.post.dto.PostResponse;
import com.smallgrouphub.backend.post.dto.PostUpdateRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/posts")
public class PostController {
    private final PostService postService;
    private final AuthService authService;

    public PostController(PostService postService, AuthService authService) {
        this.postService = postService;
        this.authService = authService;
    }

    @GetMapping
    public List<PostResponse> posts(
            @RequestParam(required = false) Long channelId,
            @RequestParam(required = false) String tag,
            @RequestParam(required = false) String q
    ) {
        // GET /api/posts?channelId=1&tag=work&q=검색어 형태로 피드를 필터링합니다.
        return postService.search(channelId, tag, q);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PostResponse create(
            @RequestHeader("X-Member-Id") Long memberId,
            @RequestHeader("X-Member-Pin") String pin,
            @Valid @RequestBody PostRequest request
    ) {
        // 작성 요청은 먼저 헤더의 멤버/PIN을 확인한 뒤 서비스에 넘깁니다.
        Member member = authService.requireMember(memberId, pin);
        return postService.create(member, request);
    }

    @PatchMapping("/{postId}")
    public PostResponse update(
            @RequestHeader("X-Member-Id") Long memberId,
            @RequestHeader("X-Member-Pin") String pin,
            @PathVariable long postId,
            @Valid @RequestBody PostUpdateRequest request
    ) {
        Member member = authService.requireMember(memberId, pin);
        return postService.update(member, postId, request);
    }

    @DeleteMapping("/{postId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @RequestHeader("X-Member-Id") Long memberId,
            @RequestHeader("X-Member-Pin") String pin,
            @PathVariable long postId
    ) {
        Member member = authService.requireMember(memberId, pin);
        postService.delete(member, postId);
    }
}
