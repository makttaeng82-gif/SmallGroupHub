package com.smallgrouphub.backend.comment;

import com.smallgrouphub.backend.member.Member;
import com.smallgrouphub.backend.post.Post;
import com.smallgrouphub.backend.post.PostService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CommentService {
    private final CommentRepository commentRepository;
    private final PostService postService;

    public CommentService(CommentRepository commentRepository, PostService postService) {
        this.commentRepository = commentRepository;
        this.postService = postService;
    }

    @Transactional
    public CommentResponse create(Member author, long postId, CommentRequest request) {
        // 삭제된 글에는 댓글을 달 수 없게 getLivePost로 확인합니다.
        Post post = postService.getLivePost(postId);
        return CommentResponse.from(commentRepository.save(new PostComment(post, author, request.body().trim())));
    }
}
