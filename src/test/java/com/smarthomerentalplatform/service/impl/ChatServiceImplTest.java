package com.smarthomerentalplatform.service.impl;

import com.smarthomerentalplatform.exception.NotFoundException;
import com.smarthomerentalplatform.model.request.CreateChatConversationRequest;
import com.smarthomerentalplatform.model.request.SendChatMessageRequest;
import com.smarthomerentalplatform.repository.ChatConversationRepository;
import com.smarthomerentalplatform.repository.ChatMessageRepository;
import com.smarthomerentalplatform.repository.PropertyRepository;
import com.smarthomerentalplatform.repository.UserRepository;
import com.smarthomerentalplatform.repository.entity.ChatConversation;
import com.smarthomerentalplatform.repository.entity.ChatMessage;
import com.smarthomerentalplatform.repository.entity.Property;
import com.smarthomerentalplatform.repository.entity.User;
import com.smarthomerentalplatform.security.CurrentUserService;
import com.smarthomerentalplatform.service.NotificationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ChatServiceImplTest {
    @Mock private ChatConversationRepository conversationRepository;
    @Mock private ChatMessageRepository messageRepository;
    @Mock private PropertyRepository propertyRepository;
    @Mock private UserRepository userRepository;
    @Mock private CurrentUserService currentUserService;
    @Mock private NotificationService notificationService;
    @InjectMocks private ChatServiceImpl service;

    @Test
    void returnsExistingConversationForSameCustomerAndProperty() {
        ChatConversation conversation = conversation();
        when(currentUserService.getCurrentUserId()).thenReturn(2L);
        when(conversationRepository.findByPropertyIdAndCustomerId(7L, 2L)).thenReturn(Optional.of(conversation));

        var response = service.createConversation(new CreateChatConversationRequest(7L));

        assertEquals(9L, response.id());
        assertEquals(7L, response.propertyId());
        verifyNoInteractions(propertyRepository, userRepository);
    }

    @Test
    void sendsMessageOnlyToConversationParticipantAndNotifiesOtherMember() {
        ChatConversation conversation = conversation();
        when(conversationRepository.findById(9L)).thenReturn(Optional.of(conversation));
        when(userRepository.findById(2L)).thenReturn(Optional.of(conversation.getCustomer()));
        when(messageRepository.save(any(ChatMessage.class))).thenAnswer(invocation -> {
            ChatMessage message = invocation.getArgument(0);
            message.setId(10L);
            return message;
        });

        var response = service.sendMessage(2L, new SendChatMessageRequest(9L, "  Hello  "));

        assertEquals(10L, response.id());
        assertEquals("Hello", response.content());
        assertNotNull(conversation.getLastMessageAt());
        verify(conversationRepository).save(conversation);
        verify(notificationService).create(eq(conversation.getOwner()), eq("Tin nhắn mới"), anyString());

        assertThrows(NotFoundException.class,
                () -> service.sendMessage(8L, new SendChatMessageRequest(9L, "Unauthorized")));
        verify(messageRepository, times(1)).save(any(ChatMessage.class));
    }

    @Test
    void validatesMessageContentAndMarksIncomingMessagesRead() {
        ChatConversation conversation = conversation();
        when(currentUserService.getCurrentUserId()).thenReturn(2L);
        when(conversationRepository.findById(9L)).thenReturn(Optional.of(conversation));
        ChatMessage unread = new ChatMessage();
        unread.setSender(conversation.getOwner());
        when(messageRepository.findByConversationIdAndSenderIdNotAndReadAtIsNull(9L, 2L))
                .thenReturn(List.of(unread));

        assertThrows(com.smarthomerentalplatform.exception.BadRequestException.class,
                () -> service.sendMessage(2L, new SendChatMessageRequest(9L, " ")));
        assertEquals(1, service.markConversationRead(9L));
        assertNotNull(unread.getReadAt());
        verify(messageRepository).saveAll(List.of(unread));
    }

    private ChatConversation conversation() {
        Property property = new Property();
        property.setTitle("Rental place");
        setId(property, 7L);
        User owner = user(1L, "Host");
        User customer = user(2L, "Guest");
        ChatConversation conversation = new ChatConversation();
        conversation.setId(9L);
        conversation.setProperty(property);
        conversation.setOwner(owner);
        conversation.setCustomer(customer);
        return conversation;
    }

    private User user(Long id, String name) {
        User user = new User();
        user.setFullName(name);
        setId(user, id);
        return user;
    }

    private void setId(Object entity, Long id) {
        try {
            var field = entity.getClass().getDeclaredField("id");
            field.setAccessible(true);
            field.set(entity, id);
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError(exception);
        }
    }
}
