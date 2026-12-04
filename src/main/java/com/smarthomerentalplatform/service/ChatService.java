package com.smarthomerentalplatform.service;

import com.smarthomerentalplatform.model.request.CreateChatConversationRequest;
import com.smarthomerentalplatform.model.request.SendChatMessageRequest;
import com.smarthomerentalplatform.model.response.ChatConversationResponse;
import com.smarthomerentalplatform.model.response.ChatMessageResponse;
import com.smarthomerentalplatform.model.response.PageResponse;

public interface ChatService {
    ChatConversationResponse createConversation(CreateChatConversationRequest request);
    PageResponse<ChatConversationResponse> getConversations(int page, int size);
    PageResponse<ChatMessageResponse> getMessages(Long conversationId, int page, int size);
    ChatMessageResponse sendMessage(Long senderId, SendChatMessageRequest request);
    int markConversationRead(Long conversationId);
    void assertParticipant(Long conversationId, Long userId);
}
