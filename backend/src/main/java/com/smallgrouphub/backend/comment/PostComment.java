package com.smallgrouphub.backend.comment;

import com.smallgrouphub.backend.member.Member;
import com.smallgrouphub.backend.post.Post;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
public class PostComment {
    // 댓글은 게시글(Post)에 달리는 짧은 대화입니다.
    // 실시간 채팅 대신 게시글 아래에 맥락을 남기는 용도입니다.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Post post;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Member author;

    @Column(nullable = false, length = 1000)
    private String body;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected PostComment() {
    }

    public PostComment(Post post, Member author, String body) {
        this.post = post;
        this.author = author;
        this.body = body;
    }

    public Long getId() {
        return id;
    }

    public Member getAuthor() {
        return author;
    }

    public String getBody() {
        return body;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
