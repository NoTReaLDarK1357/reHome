package ir.aut.ce.ap.classified_ad_backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class MessageRequest {

    @NotBlank(message = "Message content is required")
    @Size(max = 1000, message = "Message must be less than 1000 characters")
    private String content;

    @NotNull(message = "Conversation ID is required")
    private Long conversationId;

    // Constructors
    public MessageRequest() {}

    public MessageRequest(String content, Long conversationId) {
        this.content = content;
        this.conversationId = conversationId;
    }

    // Getters and Setters
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public Long getConversationId() { return conversationId; }
    public void setConversationId(Long conversationId) { this.conversationId = conversationId; }
}