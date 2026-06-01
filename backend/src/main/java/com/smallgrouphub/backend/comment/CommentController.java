package com.smallgrouphub.backend.comment;

import com.smallgrouphub.backend.member.AuthService;
import com.smallgrouphub.backend.member.Member;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts/{postId}/comments")
public class CommentController {
    private final CommentService commentService;
    private final AuthService authService;

    public CommentController(CommentService commentService, AuthService authService) {
        this.commentService = commentService;
        this.authService = authService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponse create(
            @RequestHeader("X-Member-Id") Long memberId,
            @RequestHeader("X-Member-Pin") String pin,
            @PathVariable long postId,
            @Valid @RequestBody CommentRequest request
    ) {
        Member member = authService.requireMember(memberId, pin);
        return commentService.create(member, postId, request);
    }
}
