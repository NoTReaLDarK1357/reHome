package ir.aut.ce.ap.frontend.model;

public class MessageRequest {

    private String content;
    private Long conversationId;

    public MessageRequest() {}

    public MessageRequest(String content, Long conversationId) {
        this.content = content;
        this.conversationId = conversationId;
    }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public Long getConversationId() { return conversationId; }
    public void setConversationId(Long conversationId) { this.conversationId = conversationId; }
}