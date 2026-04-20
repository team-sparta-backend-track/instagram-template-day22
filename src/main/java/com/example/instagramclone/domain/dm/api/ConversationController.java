package com.example.instagramclone.domain.dm.api;

import com.example.instagramclone.core.common.dto.ApiResponse;
import com.example.instagramclone.domain.dm.application.ConversationService;
import com.example.instagramclone.domain.dm.dto.ConversationResponse;
import com.example.instagramclone.infrastructure.security.annotation.LoginUser;
import com.example.instagramclone.infrastructure.security.dto.LoginUserInfoDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class ConversationController {

    private final ConversationService conversationService;

    @PostMapping("/api/conversations/{targetMemberId}")
    public ResponseEntity<ApiResponse<ConversationResponse>> createConversation(
            @PathVariable Long targetMemberId,
            @LoginUser LoginUserInfoDto loginUser) {

        ConversationResponse response =
                conversationService.getOrCreateConversation(loginUser.id(), targetMemberId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/api/conversations")
    public ResponseEntity<ApiResponse<List<ConversationResponse>>> getMyConversations(
            @LoginUser LoginUserInfoDto loginUser) {

        List<ConversationResponse> responses =
                conversationService.getMyConversations(loginUser.id());
        return ResponseEntity.ok(ApiResponse.success(responses));
    }

    /**
     * 대화방 삭제 (나가기).
     * DELETE /api/conversations/{conversationId}
     * - 참여자만 삭제 가능 (서비스에서 권한 검증)
     * - 대화방 + 메시지 하드 삭제
     */
    @DeleteMapping("/api/conversations/{conversationId}")
    public ResponseEntity<Void> deleteConversation(
            @PathVariable Long conversationId,
            @LoginUser LoginUserInfoDto loginUser) {

        conversationService.deleteConversation(conversationId, loginUser.id());
        return ResponseEntity.noContent().build();
    }
}
