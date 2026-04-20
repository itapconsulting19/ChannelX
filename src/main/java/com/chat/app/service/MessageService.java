package com.chat.app.service;

import com.chat.app.dto.MessageRequest;
import com.chat.app.dto.MessageResponse;
import com.chat.app.entity.Message;
import com.chat.app.entity.MessageStatus;
import com.chat.app.entity.User;
import com.chat.app.exception.ResourceNotFoundException;
import com.chat.app.repository.MessageRepository;
import com.chat.app.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class MessageService {

    private final MessageRepository messageRepository;
    private final UserRepository userRepository;

    @Transactional
    public MessageResponse sendMessage(MessageRequest request) {
        log.debug("User {} sending message to {}", request.getSenderId(), request.getReceiverId());

        User sender = userRepository.findById(request.getSenderId())
                .orElseThrow(() -> new ResourceNotFoundException("Sender not found with id: " + request.getSenderId()));
        
        User receiver = userRepository.findById(request.getReceiverId())
                .orElseThrow(() -> new ResourceNotFoundException("Receiver not found with id: " + request.getReceiverId()));

        Message message = Message.builder()
                .sender(sender)
                .receiver(receiver)
                .content(request.getContent())
                .status(MessageStatus.SENT)
                .timestamp(OffsetDateTime.now())
                .build();

        Message savedMessage = messageRepository.save(message);
        
        return mapToResponse(savedMessage);
    }

    @Transactional(readOnly = true)
    public List<MessageResponse> getConversation(Long userId1, Long userId2) {
        log.debug("Fetching conversation between {} and {}", userId1, userId2);
        
        // Ensure users exist
        if (!userRepository.existsById(userId1) || !userRepository.existsById(userId2)) {
            throw new ResourceNotFoundException("One or both users not found");
        }

        List<Message> history = messageRepository.findConversationHistory(userId1, userId2);
        return history.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Page<MessageResponse> getUserMessages(Long userId, int page, int size) {
        log.debug("Fetching messages page {} for user {}", page, userId);
        
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with id: " + userId);
        }

        Pageable pageable = PageRequest.of(page, size);
        Page<Message> messagePage = messageRepository.findUserMessages(userId, pageable);
        
        return messagePage.map(this::mapToResponse);
    }

    private MessageResponse mapToResponse(Message message) {
        return MessageResponse.builder()
                .id(message.getId())
                .senderId(message.getSender().getId())
                .receiverId(message.getReceiver().getId())
                .content(message.getContent())
                .status(message.getStatus())
                .timestamp(message.getTimestamp())
                .build();
    }
}
