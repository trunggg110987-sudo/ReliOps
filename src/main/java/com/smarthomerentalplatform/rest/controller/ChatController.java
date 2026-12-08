package com.smarthomerentalplatform.rest.controller;

import com.smarthomerentalplatform.model.request.CreateChatConversationRequest;
import com.smarthomerentalplatform.model.response.ChatConversationResponse;
import com.smarthomerentalplatform.model.response.ChatMessageResponse;
import com.smarthomerentalplatform.model.response.ChatReadReceiptResponse;
import com.smarthomerentalplatform.model.response.PageResponse;
import com.smarthomerentalplatform.rest.api.ChatApi;
import com.smarthomerentalplatform.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ChatController implements ChatApi {
    private final ChatService chatService;

    @Override
    public ResponseEntity<PageResponse<ChatConversationResponse>> getConversations(int page, int size) {
        return ResponseEntity.ok(chatService.getConversations(page, size));
    }

    @Override
    public ResponseEntity<ChatConversationResponse> createConversation(CreateChatConversationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(chatService.createConversation(request));
    }

    @Override
    public ResponseEntity<PageResponse<ChatMessageResponse>> getMessages(Long conversationId, int page, int size) {
        return ResponseEntity.ok(chatService.getMessages(conversationId, page, size));
    }

    @Override
    public ResponseEntity<ChatReadReceiptResponse> markConversationRead(Long conversationId) {
        return ResponseEntity.ok(new ChatReadReceiptResponse(conversationId,
                chatService.markConversationRead(conversationId)));
    }
}
