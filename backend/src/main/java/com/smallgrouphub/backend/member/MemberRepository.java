package com.smallgrouphub.backend.member;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {
    Optional<Member> findByDisplayName(String displayName);

    boolean existsByDisplayName(String displayName);
}
