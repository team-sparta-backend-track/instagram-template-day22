package com.example.instagramclone.domain.dm.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DirectMessageRepository extends JpaRepository<DirectMessage, Long> {
    // Day 23: 커서 페이지네이션으로 메시지 목록 조회 추가 예정

    /**
     * 대화방 삭제 전 자식 메시지들을 모두 제거한다 (FK 제약).
     * 메시지 양이 많은 대화방에서는 @Modifying + JPQL 벌크 delete 로 교체 고려.
     */
    void deleteAllByConversation(Conversation conversation);

    /**
     * 대화방의 가장 최근 메시지 1건. DM 목록의 "미리보기" 용도.
     * Spring Data 메서드 이름 규칙: Top1 = LIMIT 1, OrderByCreatedAtDesc = 최신순.
     */
    Optional<DirectMessage> findTop1ByConversationOrderByCreatedAtDesc(Conversation conversation);
}
