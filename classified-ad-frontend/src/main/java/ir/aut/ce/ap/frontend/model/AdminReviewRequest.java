package ir.aut.ce.ap.frontend.model;

public class AdminReviewRequest {

    private String decision;
    private String rejectionReason;

    public AdminReviewRequest() {}

    public AdminReviewRequest(String decision, String rejectionReason) {
        this.decision = decision;
        this.rejectionReason = rejectionReason;
    }

    public String getDecision() { return decision; }
    public void setDecision(String decision) { this.decision = decision; }

    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }
}