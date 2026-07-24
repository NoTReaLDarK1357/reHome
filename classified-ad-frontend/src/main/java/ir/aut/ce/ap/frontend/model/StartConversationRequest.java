package ir.aut.ce.ap.frontend.model;

public class StartConversationRequest {

    private Long advertisementId;
    private String firstMessage;

    public StartConversationRequest() {}

    public StartConversationRequest(Long advertisementId, String firstMessage) {
        this.advertisementId = advertisementId;
        this.firstMessage = firstMessage;
    }

    public Long getAdvertisementId() { return advertisementId; }
    public void setAdvertisementId(Long advertisementId) { this.advertisementId = advertisementId; }

    public String getFirstMessage() { return firstMessage; }
    public void setFirstMessage(String firstMessage) { this.firstMessage = firstMessage; }
}