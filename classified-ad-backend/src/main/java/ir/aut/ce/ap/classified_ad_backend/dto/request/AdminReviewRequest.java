package ir.aut.ce.ap.classified_ad_backend.dto.request;

import ir.aut.ce.ap.classified_ad_backend.entity.enums.AdStatusEnum;
import jakarta.validation.constraints.NotNull;

public class AdminReviewRequest {

    @NotNull(message = "Decision is required")
    private AdStatusEnum decision; // ACTIVE (تایید) یا REJECTED (رد)

    private String rejectionReason; // در صورت رد، الزامی است

    // Constructors
    public AdminReviewRequest() {}

    public AdminReviewRequest(AdStatusEnum decision, String rejectionReason) {
        this.decision = decision;
        this.rejectionReason = rejectionReason;
    }

    // Getters and Setters
    public AdStatusEnum getDecision() { return decision; }
    public void setDecision(AdStatusEnum decision) { this.decision = decision; }

    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }
}