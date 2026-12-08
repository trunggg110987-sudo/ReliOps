package com.smarthomerentalplatform.chat.websocket;

import com.smarthomerentalplatform.repository.converter.DatabaseJwtAuthenticationConverter;
import com.smarthomerentalplatform.security.CustomUserDetails;
import com.smarthomerentalplatform.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageDeliveryException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.stereotype.Component;

import java.security.Principal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
@RequiredArgsConstructor
public class ChatAuthenticationInterceptor implements ChannelInterceptor {
    private static final Pattern CHAT_TOPIC = Pattern.compile("^/topic/chat/(\\d+)$");

    private final JwtDecoder jwtDecoder;
    private final DatabaseJwtAuthenticationConverter authenticationConverter;
    private final ChatService chatService;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor == null || accessor.getCommand() == null) return message;
        StompCommand command = accessor.getCommand();
        if (command == StompCommand.CONNECT || command == StompCommand.STOMP) {
            authenticate(accessor);
            return message;
        }
        if (command == StompCommand.SUBSCRIBE) {
            CustomUserDetails user = currentUser(accessor.getUser());
            Matcher matcher = CHAT_TOPIC.matcher(accessor.getDestination() == null ? "" : accessor.getDestination());
            if (!matcher.matches()) throw new MessageDeliveryException("Unsupported subscription destination");
            chatService.assertParticipant(Long.valueOf(matcher.group(1)), user.getId());
            return message;
        }
        if (command == StompCommand.SEND) {
            currentUser(accessor.getUser());
            if (!"/app/chat.send".equals(accessor.getDestination())) {
                throw new MessageDeliveryException("Unsupported message destination");
            }
            return message;
        }
        return message;
    }

    private void authenticate(StompHeaderAccessor accessor) {
        String authorization = accessor.getFirstNativeHeader("Authorization");
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new MessageDeliveryException("Bearer token is required");
        }
        try {
            Authentication authentication = authenticationConverter.convert(
                    jwtDecoder.decode(authorization.substring(7).trim()));
            accessor.setUser(authentication);
        } catch (RuntimeException exception) {
            throw new MessageDeliveryException(null, "WebSocket authentication failed", exception);
        }
    }

    private CustomUserDetails currentUser(Principal principal) {
        if (!(principal instanceof Authentication authentication)
                || !(authentication.getPrincipal() instanceof CustomUserDetails userDetails)) {
            throw new MessageDeliveryException("WebSocket authentication is required");
        }
        return userDetails;
    }
}
