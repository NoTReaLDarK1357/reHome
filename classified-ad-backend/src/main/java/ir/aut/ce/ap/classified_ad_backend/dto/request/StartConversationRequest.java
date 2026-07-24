package ir.aut.ce.ap.classified_ad_backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class StartConversationRequest {

    @NotNull(message = "Advertisement ID is required")
    private Long advertisementId;

    @NotBlank(message = "First message is required")
    @Size(max = 1000, message = "Message must be less than 1000 characters")
    private String firstMessage;

    // Constructors
    public StartConversationRequest() {}

    public StartConversationRequest(Long advertisementId, String firstMessage) {
        this.advertisementId = advertisementId;
        this.firstMessage = firstMessage;
    }

    // Getters and Setters
    public Long getAdvertisementId() { return advertisementId; }
    public void setAdvertisementId(Long advertisementId) { this.advertisementId = advertisementId; }

    public String getFirstMessage() { return firstMessage; }
    public void setFirstMessage(String firstMessage) { this.firstMessage = firstMessage; }
}