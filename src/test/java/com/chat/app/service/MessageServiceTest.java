package com.chat.app.service;

import com.chat.app.dto.MessageRequest;
import com.chat.app.dto.MessageResponse;
import com.chat.app.entity.Message;
import com.chat.app.entity.MessageStatus;
import com.chat.app.entity.User;
import com.chat.app.exception.ResourceNotFoundException;
import com.chat.app.repository.MessageRepository;
import com.chat.app.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MessageServiceTest {

    @Mock
    private MessageRepository messageRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private MessageService messageService;

    private User sender;
    private User receiver;
    private Message message;

    @BeforeEach
    void setUp() {
        sender = User.builder().id(1L).username("alice").email("alice@test.com").build();
        receiver = User.builder().id(2L).username("bob").email("bob@test.com").build();
        
        message = Message.builder()
                .id(100L)
                .sender(sender)
                .receiver(receiver)
                .content("Hello World")
                .status(MessageStatus.SENT)
                .timestamp(OffsetDateTime.now())
                .build();
    }

    @Test
    void sendMessage_Success() {
        MessageRequest request = new MessageRequest();
        request.setSenderId(1L);
        request.setReceiverId(2L);
        request.setContent("Hello World");

        when(userRepository.findById(1L)).thenReturn(Optional.of(sender));
        when(userRepository.findById(2L)).thenReturn(Optional.of(receiver));
        when(messageRepository.save(any(Message.class))).thenReturn(message);

        MessageResponse response = messageService.sendMessage(request);

        assertNotNull(response);
        assertEquals(100L, response.getId());
        assertEquals("Hello World", response.getContent());
        assertEquals(MessageStatus.SENT, response.getStatus());

        ArgumentCaptor<Message> messageCaptor = ArgumentCaptor.forClass(Message.class);
        verify(messageRepository).save(messageCaptor.capture());
        
        Message savedMessage = messageCaptor.getValue();
        assertEquals(1L, savedMessage.getSender().getId());
        assertEquals(2L, savedMessage.getReceiver().getId());
        assertEquals("Hello World", savedMessage.getContent());
    }

    @Test
    void sendMessage_UserNotFound() {
        MessageRequest request = new MessageRequest();
        request.setSenderId(1L);
        request.setReceiverId(2L);
        request.setContent("Hello World");

        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> messageService.sendMessage(request));
        verify(messageRepository, never()).save(any(Message.class));
    }

    @Test
    void getConversation_Success() {
        when(userRepository.existsById(1L)).thenReturn(true);
        when(userRepository.existsById(2L)).thenReturn(true);
        when(messageRepository.findConversationHistory(1L, 2L)).thenReturn(List.of(message));

        List<MessageResponse> responses = messageService.getConversation(1L, 2L);

        assertFalse(responses.isEmpty());
        assertEquals(1, responses.size());
        assertEquals("Hello World", responses.get(0).getContent());
    }

    @Test
    void getUserMessages_Success() {
        when(userRepository.existsById(1L)).thenReturn(true);
        Page<Message> messagePage = new PageImpl<>(List.of(message));
        when(messageRepository.findUserMessages(eq(1L), any(Pageable.class))).thenReturn(messagePage);

        Page<MessageResponse> responsePage = messageService.getUserMessages(1L, 0, 20);

        assertNotNull(responsePage);
        assertEquals(1, responsePage.getTotalElements());
        assertEquals("Hello World", responsePage.getContent().get(0).getContent());
    }
}
