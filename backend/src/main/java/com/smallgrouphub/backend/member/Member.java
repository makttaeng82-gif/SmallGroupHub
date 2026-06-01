package com.smallgrouphub.backend.member;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
public class Member {
    // JPA Entity는 DB 테이블과 매핑되는 클래스입니다.
    // Member 한 행은 이 앱을 쓰는 사람 한 명을 의미합니다.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String displayName;

    @Column(nullable = false, length = 80)
    private String pin;

    // ADMIN은 멤버/채널 관리 가능, MEMBER는 일반 작성자입니다.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role = Role.MEMBER;

    @Column(nullable = false)
    private boolean active = true;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected Member() {
    }

    public Member(String displayName, String pin, Role role) {
        this.displayName = displayName;
        this.pin = pin;
        this.role = role;
    }

    public Long getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getPin() {
        return pin;
    }

    public void setPin(String pin) {
        this.pin = pin;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
