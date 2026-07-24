package ir.aut.ce.ap.classified_ad_backend.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "messages")
public class MessageEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "content", nullable = false, length = 1000)
    private String content;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "conversation_id", nullable = false)
    private ConversationEntity conversation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sender_id", nullable = false)
    private UserEntity sender;

    @CreationTimestamp
    @Column(name = "sent_at", updatable = false)
    private LocalDateTime sentAt;

    // *** اضافه شده: وضعیت خوانده شده ***
    @Column(name = "is_read", nullable = false)
    private boolean read = false;

    public MessageEntity() {}

    public MessageEntity(String content, ConversationEntity conversation, UserEntity sender) {
        this.content = content;
        this.conversation = conversation;
        this.sender = sender;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public ConversationEntity getConversation() { return conversation; }
    public void setConversation(ConversationEntity conversation) { this.conversation = conversation; }

    public UserEntity getSender() { return sender; }
    public void setSender(UserEntity sender) { this.sender = sender; }

    public LocalDateTime getSentAt() { return sentAt; }

    // *** Getter و Setter جدید ***
    public boolean isRead() { return read; }
    public void setRead(boolean read) { this.read = read; }
}