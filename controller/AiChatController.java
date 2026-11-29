package com.eduassess.ai_chat_service.controller;

import com.eduassess.ai_chat_service.dto.ChatConversationDetailDTO;
import com.eduassess.ai_chat_service.dto.ChatConversationSummaryDTO;
import com.eduassess.ai_chat_service.dto.ChatMessageDTO;
import com.eduassess.ai_chat_service.dto.ChatRequest;
import com.eduassess.ai_chat_service.dto.ChatResponse;
import com.eduassess.ai_chat_service.dto.CreateConversationRequest;
import com.eduassess.ai_chat_service.service.AiChatService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/ai")
public class AiChatController {

    private final AiChatService aiChatService;

    public AiChatController(AiChatService aiChatService) {
        this.aiChatService = aiChatService;
    }

    @PostMapping("/chat")
    public ResponseEntity<ChatResponse> chat(
            @Valid @RequestBody ChatRequest body,
            Authentication authentication,
            HttpServletRequest request) {

        String username = authentication.getName();
        String role = extractRole(authentication);
        String authHeader = request.getHeader("Authorization");

        return ResponseEntity.ok(aiChatService.chat(body, username, role, authHeader));
    }

    @GetMapping("/conversations")
    public ResponseEntity<List<ChatConversationSummaryDTO>> getConversations(Authentication authentication) {
        return ResponseEntity.ok(aiChatService.getMyConversations(authentication.getName()));
    }

    @GetMapping("/conversations/{conversationId}")
    public ResponseEntity<ChatConversationDetailDTO> getConversation(
            @PathVariable Long conversationId,
            Authentication authentication) {
        return ResponseEntity.ok(aiChatService.getConversation(conversationId, authentication.getName()));
    }

    @PostMapping("/conversations")
    public ResponseEntity<ChatConversationSummaryDTO> createConversation(
            @Valid @RequestBody(required = false) CreateConversationRequest body,
            Authentication authentication) {
        ChatConversationSummaryDTO created = aiChatService.createConversation(
                body,
                authentication.getName(),
                extractRole(authentication)
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @DeleteMapping("/conversations/{conversationId}")
    public ResponseEntity<Map<String, String>> deleteConversation(
            @PathVariable Long conversationId,
            Authentication authentication) {
        aiChatService.deleteConversation(conversationId, authentication.getName());
        return ResponseEntity.ok(Map.of("message", "Conversation deleted successfully"));
    }

    @GetMapping("/conversations/{conversationId}/messages")
    public ResponseEntity<List<ChatMessageDTO>> getConversationMessages(
            @PathVariable Long conversationId,
            Authentication authentication) {
        return ResponseEntity.ok(aiChatService.getConversationMessages(conversationId, authentication.getName()));
    }

    private static String extractRole(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .map(a -> a.getAuthority().replace("ROLE_", ""))
                .findFirst()
                .orElse("STUDENT");
    }
}
