package com.example.instagramclone.domain.dm.domain;

import com.example.instagramclone.domain.member.domain.Member;
import com.example.instagramclone.domain.member.domain.MemberRepository;
import com.example.instagramclone.domain.post.infrastructure.PostGridQueryHelper;
import com.example.instagramclone.infrastructure.persistence.QueryDslConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * ConversationRepository 통합 테스트 (@DataJpaTest / H2).
 * - findByParticipants(): A-B, B-A 두 순서 모두에서 같은 대화방을 찾는다.
 * - findAllByMemberId(): 내가 참여한 대화방을 최신순으로 가져온다.
 */
@DataJpaTest
@Import({QueryDslConfig.class, PostGridQueryHelper.class})
class ConversationRepositoryTest {

    @Autowired
    private ConversationRepository conversationRepository;

    @Autowired
    private DirectMessageRepository directMessageRepository;

    @Autowired
    private MemberRepository memberRepository;

    private Member koo;
    private Member kuromi;
    private Member mamel;

    @BeforeEach
    void setUp() {
        koo = memberRepository.save(buildMember("koo"));
        kuromi = memberRepository.save(buildMember("kuromi"));
        mamel = memberRepository.save(buildMember("mamel"));
    }

    private Member buildMember(String username) {
        return Member.builder()
                .username(username)
                .password("encoded_pw")
                .email(username + "@test.com")
                .name(username)
                .build();
    }

    @Nested
    @DisplayName("findByParticipants()")
    class FindByParticipants {

        @Test
        @DisplayName("A-B 순서로 저장한 대화방을 B-A 순서로도 찾는다")
        void finds_conversation_regardless_of_order() {
            Conversation saved = conversationRepository.save(Conversation.create(koo, kuromi));

            Optional<Conversation> forward = conversationRepository
                    .findByParticipants(koo.getId(), kuromi.getId());
            Optional<Conversation> reverse = conversationRepository
                    .findByParticipants(kuromi.getId(), koo.getId());

            assertThat(forward).isPresent()
                    .get().extracting(Conversation::getId).isEqualTo(saved.getId());
            assertThat(reverse).isPresent()
                    .get().extracting(Conversation::getId).isEqualTo(saved.getId());
        }

        @Test
        @DisplayName("참여자 조합이 일치하지 않으면 빈 Optional 을 반환한다")
        void returns_empty_when_not_found() {
            conversationRepository.save(Conversation.create(koo, kuromi));

            Optional<Conversation> result = conversationRepository
                    .findByParticipants(koo.getId(), mamel.getId());

            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("DirectMessageRepository.findTop1ByConversationOrderByCreatedAtDesc()")
    class FindTopLastMessage {

        @Test
        @DisplayName("대화방의 가장 최근 메시지 1건을 반환한다")
        void returns_most_recent_message() {
            Conversation c = conversationRepository.save(Conversation.create(koo, kuromi));
            directMessageRepository.save(DirectMessage.create(c, koo, "첫 메시지"));
            directMessageRepository.save(DirectMessage.create(c, kuromi, "두 번째"));
            DirectMessage last = directMessageRepository.save(
                    DirectMessage.create(c, koo, "마지막"));

            Optional<DirectMessage> result =
                    directMessageRepository.findTop1ByConversationOrderByCreatedAtDesc(c);

            assertThat(result).isPresent()
                    .get().extracting(DirectMessage::getId).isEqualTo(last.getId());
        }

        @Test
        @DisplayName("메시지가 없는 대화방이면 빈 Optional 을 반환한다")
        void returns_empty_when_no_messages() {
            Conversation c = conversationRepository.save(Conversation.create(koo, kuromi));

            Optional<DirectMessage> result =
                    directMessageRepository.findTop1ByConversationOrderByCreatedAtDesc(c);

            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("findAllByMemberId()")
    class FindAllByMemberId {

        @Test
        @DisplayName("내가 참여한 대화방만 반환한다")
        void returns_only_my_conversations() {
            conversationRepository.save(Conversation.create(koo, kuromi));   // 내 것
            conversationRepository.save(Conversation.create(koo, mamel));    // 내 것
            conversationRepository.save(Conversation.create(kuromi, mamel)); // 남의 것

            List<Conversation> mine = conversationRepository.findAllByMemberId(koo.getId());

            assertThat(mine).hasSize(2);
            assertThat(mine).allSatisfy(c ->
                    assertThat(c.isParticipant(koo.getId())).isTrue());
        }
    }
}
