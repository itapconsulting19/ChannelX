package com.chat.app.dto;

import com.chat.app.entity.MessageStatus;
import lombok.Builder;
import lombok.Data;

import java.time.OffsetDateTime;

@Data
@Builder
public class MessageResponse {
    private Long id;
    private Long senderId;
    private Long receiverId;
    private String content;
    private MessageStatus status;
    private OffsetDateTime timestamp;
}
