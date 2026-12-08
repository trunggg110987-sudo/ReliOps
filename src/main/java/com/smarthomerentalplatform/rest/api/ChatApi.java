package com.smarthomerentalplatform.rest.api;

import com.smarthomerentalplatform.model.request.CreateChatConversationRequest;
import com.smarthomerentalplatform.model.response.ChatConversationResponse;
import com.smarthomerentalplatform.model.response.ChatMessageResponse;
import com.smarthomerentalplatform.model.response.ChatReadReceiptResponse;
import com.smarthomerentalplatform.model.response.PageResponse;
import com.smarthomerentalplatform.util.AppConstant;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@RequestMapping("/api/v1/chat/conversations")
public interface ChatApi {
    @GetMapping
    ResponseEntity<PageResponse<ChatConversationResponse>> getConversations(
            @RequestParam(defaultValue = "" + AppConstant.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = "" + AppConstant.DEFAULT_PAGE_SIZE) int size);

    @PostMapping
    ResponseEntity<ChatConversationResponse> createConversation(
            @Valid @RequestBody CreateChatConversationRequest request);

    @GetMapping("/{conversationId}/messages")
    ResponseEntity<PageResponse<ChatMessageResponse>> getMessages(
            @PathVariable Long conversationId,
            @RequestParam(defaultValue = "" + AppConstant.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = "" + AppConstant.DEFAULT_PAGE_SIZE) int size);

    @PostMapping("/{conversationId}/read")
    ResponseEntity<ChatReadReceiptResponse> markConversationRead(@PathVariable Long conversationId);
}
