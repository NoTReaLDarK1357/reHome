package ir.aut.ce.ap.classified_ad_backend.dto.response;

import ir.aut.ce.ap.classified_ad_backend.entity.ConversationEntity;
import ir.aut.ce.ap.classified_ad_backend.entity.MessageEntity;

import java.time.LocalDateTime;

public class ConversationResponse {

    private Long id;
    private Long advertisementId;
    private String advertisementTitle;
    private Long otherUserId;
    private String otherUserName;
    private String lastMessage;
    private LocalDateTime lastMessageTime;
    private LocalDateTime createdAt;
    private long unreadCount; // *** اضافه شده ***

    public ConversationResponse(ConversationEntity entity, Long currentUserId, long unreadCount) {
        this.id = entity.getId();
        this.advertisementId = entity.getAdvertisement().getId();
        this.advertisementTitle = entity.getAdvertisement().getTitle();
        this.unreadCount = unreadCount; // *** مقداردهی ***

        if (entity.getBuyer().getId().equals(currentUserId)) {
            this.otherUserId = entity.getSeller().getId();
            this.otherUserName = entity.getSeller().getFullName();
        } else {
            this.otherUserId = entity.getBuyer().getId();
            this.otherUserName = entity.getBuyer().getFullName();
        }

        if (!entity.getMessages().isEmpty()) {
            MessageEntity lastMsg = entity.getMessages().get(entity.getMessages().size() - 1);
            this.lastMessage = lastMsg.getContent();
            this.lastMessageTime = lastMsg.getSentAt();
        }

        this.createdAt = entity.getCreatedAt();
    }

    // Getters and Setters

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getAdvertisementId() { return advertisementId; }
    public void setAdvertisementId(Long advertisementId) { this.advertisementId = advertisementId; }

    public String getAdvertisementTitle() { return advertisementTitle; }
    public void setAdvertisementTitle(String advertisementTitle) { this.advertisementTitle = advertisementTitle; }

    public Long getOtherUserId() { return otherUserId; }
    public void setOtherUserId(Long otherUserId) { this.otherUserId = otherUserId; }

    public String getOtherUserName() { return otherUserName; }
    public void setOtherUserName(String otherUserName) { this.otherUserName = otherUserName; }

    public String getLastMessage() { return lastMessage; }
    public void setLastMessage(String lastMessage) { this.lastMessage = lastMessage; }

    public LocalDateTime getLastMessageTime() { return lastMessageTime; }
    public void setLastMessageTime(LocalDateTime lastMessageTime) { this.lastMessageTime = lastMessageTime; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public long getUnreadCount() { return unreadCount; } // *** اضافه شده ***
    public void setUnreadCount(long unreadCount) { this.unreadCount = unreadCount; }
}