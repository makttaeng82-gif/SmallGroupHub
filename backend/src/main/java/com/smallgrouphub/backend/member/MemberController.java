package com.smallgrouphub.backend.member;

import com.smallgrouphub.backend.common.ApiException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/members")
public class MemberController {
    private final MemberRepository memberRepository;
    private final AuthService authService;

    public MemberController(MemberRepository memberRepository, AuthService authService) {
        this.memberRepository = memberRepository;
        this.authService = authService;
    }

    @GetMapping
    public List<MemberResponse> members() {
        return memberRepository.findAll().stream().map(MemberResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MemberResponse create(
            @RequestHeader("X-Member-Id") Long memberId,
            @RequestHeader("X-Member-Pin") String pin,
            @Valid @RequestBody CreateMemberRequest request
    ) {
        authService.requireAdmin(memberId, pin);
        if (memberRepository.existsByDisplayName(request.displayName().trim())) {
            throw new ApiException(HttpStatus.CONFLICT, "이미 있는 이름입니다.");
        }
        return MemberResponse.from(memberRepository.save(new Member(
                request.displayName().trim(),
                request.pin().trim(),
                request.role()
        )));
    }

    public record CreateMemberRequest(
            @NotBlank @Size(max = 40) String displayName,
            @NotBlank @Size(min = 4, max = 20) String pin,
            @NotNull Role role
    ) {
    }
}
