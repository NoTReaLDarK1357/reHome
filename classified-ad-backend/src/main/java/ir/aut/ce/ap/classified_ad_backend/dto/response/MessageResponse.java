package ir.aut.ce.ap.classified_ad_backend.dto.response;

import ir.aut.ce.ap.classified_ad_backend.entity.MessageEntity;

import java.time.LocalDateTime;

public class MessageResponse {

    private Long id;
    private String content;
    private Long senderId;
    private String senderName;
    private LocalDateTime sentAt;
    private boolean read; // *** اضافه شد ***

    public MessageResponse(MessageEntity entity) {
        this.id = entity.getId();
        this.content = entity.getContent();
        this.senderId = entity.getSender().getId();
        this.senderName = entity.getSender().getFullName();
        this.sentAt = entity.getSentAt();
        this.read = entity.isRead(); // *** مقداردهی ***

    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public Long getSenderId() { return senderId; }
    public void setSenderId(Long senderId) { this.senderId = senderId; }

    public String getSenderName() { return senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName; }

    public LocalDateTime getSentAt() { return sentAt; }
    public void setSentAt(LocalDateTime sentAt) { this.sentAt = sentAt; }

    public boolean isRead() { return read; } // *** اضافه شد ***
    public void setRead(boolean read) { this.read = read; }
}