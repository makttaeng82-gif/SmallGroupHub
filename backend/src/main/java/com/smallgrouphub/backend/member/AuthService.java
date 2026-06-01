package com.smallgrouphub.backend.member;

import com.smallgrouphub.backend.common.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final MemberRepository memberRepository;

    public AuthService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    public Member requireMember(Long memberId, String pin) {
        // 이 프로젝트는 JWT/OAuth 대신 간단한 헤더 기반 인증을 씁니다.
        // 프론트는 요청마다 X-Member-Id, X-Member-Pin을 보내고 백엔드는 DB 값과 비교합니다.
        if (memberId == null || pin == null || pin.isBlank()) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "멤버 ID와 PIN이 필요합니다.");
        }
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "멤버를 찾을 수 없습니다."));
        if (!member.isActive() || !member.getPin().equals(pin)) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "PIN이 일치하지 않습니다.");
        }
        return member;
    }

    public Member requireAdmin(Long memberId, String pin) {
        // 멤버 추가, 채널 생성 같은 관리 기능은 ADMIN만 허용합니다.
        Member member = requireMember(memberId, pin);
        if (member.getRole() != Role.ADMIN) {
            throw new ApiException(HttpStatus.FORBIDDEN, "관리자 권한이 필요합니다.");
        }
        return member;
    }
}
