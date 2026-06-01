package com.smallgrouphub.backend.channel;

import com.smallgrouphub.backend.common.ApiException;
import com.smallgrouphub.backend.member.AuthService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/channels")
public class ChannelController {
    private final ChannelRepository channelRepository;
    private final AuthService authService;

    public ChannelController(ChannelRepository channelRepository, AuthService authService) {
        this.channelRepository = channelRepository;
        this.authService = authService;
    }

    @GetMapping
    public List<ChannelResponse> channels() {
        // 화면 왼쪽 사이드바에 표시할 활성 채널 목록입니다.
        return channelRepository.findByArchivedFalseOrderByNameAsc().stream().map(ChannelResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ChannelResponse create(
            @RequestHeader("X-Member-Id") Long memberId,
            @RequestHeader("X-Member-Pin") String pin,
            @Valid @RequestBody CreateChannelRequest request
    ) {
        // 채널 생성은 관리자만 허용합니다.
        authService.requireAdmin(memberId, pin);
        if (channelRepository.existsBySlug(request.slug().trim())) {
            throw new ApiException(HttpStatus.CONFLICT, "이미 있는 채널입니다.");
        }
        return ChannelResponse.from(channelRepository.save(new Channel(request.name().trim(), request.slug().trim())));
    }

    public record CreateChannelRequest(
            @NotBlank @Size(max = 40) String name,
            @NotBlank @Size(max = 40) @Pattern(regexp = "^[a-z0-9-]+$") String slug
    ) {
    }
}
