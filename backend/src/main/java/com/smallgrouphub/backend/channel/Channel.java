package com.smallgrouphub.backend.channel;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
public class Channel {
    // 채널은 Slack의 채널처럼 피드를 분류하는 공간입니다.
    // 예: 공지, 자료, 잡담, 할일.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String name;

    @Column(nullable = false, unique = true, length = 40)
    private String slug;

    @Column(nullable = false)
    private boolean archived = false;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected Channel() {
    }

    public Channel(String name, String slug) {
        this.name = name;
        this.slug = slug;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getSlug() {
        return slug;
    }

    public boolean isArchived() {
        return archived;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
