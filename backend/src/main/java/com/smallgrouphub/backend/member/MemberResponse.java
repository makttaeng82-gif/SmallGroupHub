package com.smallgrouphub.backend.member;

public record MemberResponse(
        Long id,
        String displayName,
        Role role,
        boolean active
) {
    public static MemberResponse from(Member member) {
        return new MemberResponse(member.getId(), member.getDisplayName(), member.getRole(), member.isActive());
    }
}
