package com.smallgrouphub.backend.post;

import com.smallgrouphub.backend.channel.Channel;
import com.smallgrouphub.backend.member.Member;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
public class Post {
    // Post는 피드에 표시되는 핵심 데이터입니다.
    // 일반 메모, 링크, 공지, 할 일, 결정사항을 모두 이 테이블에 저장합니다.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 여러 게시글이 하나의 채널에 속합니다. 예: 공지, 자료, 잡담.
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Channel channel;

    // 작성자 정보입니다. 수정/삭제 권한을 검사할 때 사용합니다.
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Member author;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PostType type = PostType.NOTE;

    @Column(nullable = false, length = 120)
    private String title;

    @Column(nullable = false, length = 4000)
    private String body;

    @Column(length = 2048)
    private String url;

    // 태그는 별도 Entity까지 만들지 않고 문자열 목록으로 저장합니다.
    // MVP에서는 이 방식이 단순하고 충분합니다.
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "post_tags", joinColumns = @JoinColumn(name = "post_id"))
    @Column(name = "tag", length = 40)
    private Set<String> tags = new LinkedHashSet<>();

    @Column(nullable = false)
    private boolean pinned = false;

    // 실제 DB 행을 삭제하지 않고 deletedAt만 채우는 soft delete 방식입니다.
    // 실수로 지운 글을 나중에 복구하거나 감사 로그를 만들 때 유리합니다.
    private Instant deletedAt;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    @Column(nullable = false)
    private Instant updatedAt = Instant.now();

    protected Post() {
    }

    public Post(Channel channel, Member author, PostType type, String title, String body, String url, Set<String> tags) {
        this.channel = channel;
        this.author = author;
        this.type = type;
        this.title = title;
        this.body = body;
        this.url = url;
        this.tags = tags;
    }

    @PreUpdate
    void markUpdated() {
        updatedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Channel getChannel() {
        return channel;
    }

    public Member getAuthor() {
        return author;
    }

    public PostType getType() {
        return type;
    }

    public void setType(PostType type) {
        this.type = type;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public Set<String> getTags() {
        return tags;
    }

    public void setTags(Set<String> tags) {
        this.tags = tags;
    }

    public boolean isPinned() {
        return pinned;
    }

    public void setPinned(boolean pinned) {
        this.pinned = pinned;
    }

    public Instant getDeletedAt() {
        return deletedAt;
    }

    public void softDelete() {
        deletedAt = Instant.now();
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
