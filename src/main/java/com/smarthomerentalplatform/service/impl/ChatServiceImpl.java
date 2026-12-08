package com.smarthomerentalplatform.service.impl;

import com.smarthomerentalplatform.exception.BadRequestException;
import com.smarthomerentalplatform.exception.ErrorInfo;
import com.smarthomerentalplatform.exception.NotFoundException;
import com.smarthomerentalplatform.exception.code.DomainCode;
import com.smarthomerentalplatform.model.request.CreateChatConversationRequest;
import com.smarthomerentalplatform.model.request.SendChatMessageRequest;
import com.smarthomerentalplatform.model.response.ChatConversationResponse;
import com.smarthomerentalplatform.model.response.ChatMessageResponse;
import com.smarthomerentalplatform.model.response.PageResponse;
import com.smarthomerentalplatform.repository.ChatConversationRepository;
import com.smarthomerentalplatform.repository.ChatMessageRepository;
import com.smarthomerentalplatform.repository.PropertyRepository;
import com.smarthomerentalplatform.repository.UserRepository;
import com.smarthomerentalplatform.repository.entity.ChatConversation;
import com.smarthomerentalplatform.repository.entity.ChatMessage;
import com.smarthomerentalplatform.repository.entity.Property;
import com.smarthomerentalplatform.repository.entity.User;
import com.smarthomerentalplatform.repository.status.PropertyStatus;
import com.smarthomerentalplatform.security.CurrentUserService;
import com.smarthomerentalplatform.service.ChatService;
import com.smarthomerentalplatform.service.NotificationService;
import com.smarthomerentalplatform.util.AppConstant;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {
    private final ChatConversationRepository conversationRepository;
    private final ChatMessageRepository messageRepository;
    private final PropertyRepository propertyRepository;
    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public ChatConversationResponse createConversation(CreateChatConversationRequest request) {
        if (request == null || request.getPropertyId() == null || request.getPropertyId() < 1) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
        Long customerId = currentUserService.getCurrentUserId();
        var existing = conversationRepository.findByPropertyIdAndCustomerId(request.getPropertyId(), customerId);
        if (existing.isPresent()) return toResponse(existing.get());
        Property property = propertyRepository.findByIdAndStatus(request.getPropertyId(), PropertyStatus.PUBLISHED)
                .orElseThrow(() -> new NotFoundException(new ErrorInfo(DomainCode.PROPERTY_NOT_FOUND)));
        if (property.getOwner().getId().equals(customerId)) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new NotFoundException(new ErrorInfo(DomainCode.USER_NOT_FOUND)));
        ChatConversation conversation = new ChatConversation();
        conversation.setProperty(property);
        conversation.setOwner(property.getOwner());
        conversation.setCustomer(customer);
        conversation.setCreatedAt(Instant.now());
        return toResponse(conversationRepository.save(conversation));
    }

    @Override
    public PageResponse<ChatConversationResponse> getConversations(int page, int size) {
        validatePage(page, size);
        Long userId = currentUserService.getCurrentUserId();
        Page<ChatConversation> conversations = conversationRepository.findByCustomerIdOrOwnerIdOrderByLastMessageAtDesc(
                userId, userId, PageRequest.of(page, size));
        List<ChatConversationResponse> content = new ArrayList<>();
        for (ChatConversation conversation : conversations.getContent()) content.add(toResponse(conversation));
        return new PageResponse<>(content, conversations.getNumber(), conversations.getSize(),
                conversations.getTotalElements(), conversations.getTotalPages(), conversations.isLast());
    }

    @Override
    public PageResponse<ChatMessageResponse> getMessages(Long conversationId, int page, int size) {
        validatePage(page, size);
        assertParticipant(conversationId, currentUserService.getCurrentUserId());
        Page<ChatMessage> messages = messageRepository.findByConversationIdOrderBySentAtDesc(
                conversationId, PageRequest.of(page, size));
        List<ChatMessageResponse> content = new ArrayList<>();
        for (ChatMessage message : messages.getContent()) content.add(toResponse(message));
        return new PageResponse<>(content, messages.getNumber(), messages.getSize(), messages.getTotalElements(),
                messages.getTotalPages(), messages.isLast());
    }

    @Override
    @Transactional
    public ChatMessageResponse sendMessage(Long senderId, SendChatMessageRequest request) {
        if (senderId == null || senderId < 1 || request == null || request.getConversationId() == null
                || request.getConversationId() < 1 || request.getContent() == null
                || request.getContent().isBlank() || request.getContent().length() > 4000) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
        ChatConversation conversation = findConversation(request.getConversationId());
        assertParticipant(conversation, senderId);
        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new NotFoundException(new ErrorInfo(DomainCode.USER_NOT_FOUND)));
        ChatMessage message = new ChatMessage();
        message.setConversation(conversation);
        message.setSender(sender);
        message.setContent(request.getContent().trim());
        message.setSentAt(Instant.now());
        ChatMessage saved = messageRepository.save(message);
        conversation.setLastMessageAt(saved.getSentAt());
        conversationRepository.save(conversation);
        User recipient = senderId.equals(conversation.getOwner().getId())
                ? conversation.getCustomer() : conversation.getOwner();
        notificationService.create(recipient, "Tin nhắn mới", "Bạn có tin nhắn mới về "
                + conversation.getProperty().getTitle());
        return toResponse(saved);
    }

    @Override
    @Transactional
    public int markConversationRead(Long conversationId) {
        Long userId = currentUserService.getCurrentUserId();
        assertParticipant(conversationId, userId);
        List<ChatMessage> unreadMessages = messageRepository
                .findByConversationIdAndSenderIdNotAndReadAtIsNull(conversationId, userId);
        Instant readAt = Instant.now();
        for (ChatMessage message : unreadMessages) message.setReadAt(readAt);
        messageRepository.saveAll(unreadMessages);
        return unreadMessages.size();
    }

    @Override
    public void assertParticipant(Long conversationId, Long userId) {
        if (conversationId == null || conversationId < 1 || userId == null || userId < 1) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
        assertParticipant(findConversation(conversationId), userId);
    }

    private void assertParticipant(ChatConversation conversation, Long userId) {
        if (!conversation.getCustomer().getId().equals(userId) && !conversation.getOwner().getId().equals(userId)) {
            throw new NotFoundException(new ErrorInfo(DomainCode.CHAT_CONVERSATION_NOT_FOUND));
        }
    }

    private ChatConversation findConversation(Long conversationId) {
        if (conversationId == null || conversationId < 1) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
        return conversationRepository.findById(conversationId)
                .orElseThrow(() -> new NotFoundException(new ErrorInfo(DomainCode.CHAT_CONVERSATION_NOT_FOUND)));
    }

    private void validatePage(int page, int size) {
        if (page < 0 || size < 1 || size > AppConstant.MAX_PAGE_SIZE) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
    }

    private ChatConversationResponse toResponse(ChatConversation conversation) {
        return new ChatConversationResponse(conversation.getId(), conversation.getProperty().getId(),
                conversation.getProperty().getTitle(), conversation.getOwner().getId(),
                conversation.getOwner().getFullName(), conversation.getCustomer().getId(),
                conversation.getCustomer().getFullName(), conversation.getCreatedAt(), conversation.getLastMessageAt());
    }

    private ChatMessageResponse toResponse(ChatMessage message) {
        return new ChatMessageResponse(message.getId(), message.getConversation().getId(), message.getSender().getId(),
                message.getSender().getFullName(), message.getContent(), message.getSentAt(), message.getReadAt());
    }
}
