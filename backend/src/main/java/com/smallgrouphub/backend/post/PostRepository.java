package com.smallgrouphub.backend.post;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PostRepository extends JpaRepository<Post, Long> {
    // 피드 조회용 검색 쿼리입니다.
    // channelId, tag, q가 null이면 해당 조건은 무시됩니다.
    // pinned desc로 고정글을 먼저 보여주고, 그 다음 최신순으로 정렬합니다.
    @Query("""
            select distinct p from Post p
            left join p.tags t
            where p.deletedAt is null
              and (:channelId is null or p.channel.id = :channelId)
              and (:tag is null or t = :tag)
              and (:q is null or lower(p.title) like lower(concat('%', :q, '%'))
                    or lower(p.body) like lower(concat('%', :q, '%'))
                    or lower(coalesce(p.url, '')) like lower(concat('%', :q, '%')))
            order by p.pinned desc, p.createdAt desc
            """)
    List<Post> search(@Param("channelId") Long channelId, @Param("tag") String tag, @Param("q") String q);
}
