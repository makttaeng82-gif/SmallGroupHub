package com.smallgrouphub.backend.config;

import com.smallgrouphub.backend.channel.Channel;
import com.smallgrouphub.backend.channel.ChannelRepository;
import com.smallgrouphub.backend.member.Member;
import com.smallgrouphub.backend.member.MemberRepository;
import com.smallgrouphub.backend.member.Role;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
    private final MemberRepository memberRepository;
    private final ChannelRepository channelRepository;

    public DataInitializer(MemberRepository memberRepository, ChannelRepository channelRepository) {
        this.memberRepository = memberRepository;
        this.channelRepository = channelRepository;
    }

    @Override
    public void run(String... args) {
        // 개발용 초기 데이터입니다.
        // DB가 비어 있을 때만 관리자 계정과 기본 채널을 만들어 첫 실행을 바로 확인할 수 있게 합니다.
        if (!memberRepository.existsByDisplayName("admin")) {
            memberRepository.save(new Member("admin", "1234", Role.ADMIN));
        }
        seedChannel("공지", "notice");
        seedChannel("자료", "resources");
        seedChannel("잡담", "general");
        seedChannel("할일", "tasks");
    }

    private void seedChannel(String name, String slug) {
        // slug는 URL이나 내부 식별자에 쓰기 좋은 영문 채널 코드입니다.
        if (!channelRepository.existsBySlug(slug)) {
            channelRepository.save(new Channel(name, slug));
        }
    }
}
