package com.smarthomerentalplatform.chat.websocket;

import com.smarthomerentalplatform.model.request.SendChatMessageRequest;
import com.smarthomerentalplatform.model.response.ChatMessageResponse;
import com.smarthomerentalplatform.security.CustomUserDetails;
import com.smarthomerentalplatform.service.ChatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
public class ChatWebSocketController {
    private final ChatService chatService;
    private final SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/chat.send")
    public void sendMessage(@Valid @Payload SendChatMessageRequest request, Principal principal) {
        if (!(principal instanceof Authentication authentication)
                || !(authentication.getPrincipal() instanceof CustomUserDetails userDetails)) {
            throw new IllegalStateException("Authenticated WebSocket user is required");
        }
        ChatMessageResponse message = chatService.sendMessage(userDetails.getId(), request);
        messagingTemplate.convertAndSend("/topic/chat/" + message.conversationId(), message);
    }
}
