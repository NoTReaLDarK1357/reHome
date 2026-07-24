package ir.aut.ce.ap.classified_ad_backend.dto.response;

import ir.aut.ce.ap.classified_ad_backend.entity.AdminReviewEntity;
import ir.aut.ce.ap.classified_ad_backend.entity.enums.AdStatusEnum;

import java.time.LocalDateTime;

public class AdminReviewResponse {

    private Long id;
    private Long advertisementId;
    private String advertisementTitle;
    private Long adminId;
    private String adminName;
    private AdStatusEnum decision;
    private String rejectionReason;
    private LocalDateTime reviewedAt;

    public AdminReviewResponse(AdminReviewEntity entity) {
        this.id = entity.getId();
        this.advertisementId = entity.getAdvertisement().getId();
        this.advertisementTitle = entity.getAdvertisement().getTitle();
        this.adminId = entity.getAdmin().getId();
        this.adminName = entity.getAdmin().getFullName();
        this.decision = entity.getDecision();
        this.rejectionReason = entity.getRejectionReason();
        this.reviewedAt = entity.getReviewedAt();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getAdvertisementId() { return advertisementId; }
    public void setAdvertisementId(Long advertisementId) { this.advertisementId = advertisementId; }

    public String getAdvertisementTitle() { return advertisementTitle; }
    public void setAdvertisementTitle(String advertisementTitle) { this.advertisementTitle = advertisementTitle; }

    public Long getAdminId() { return adminId; }
    public void setAdminId(Long adminId) { this.adminId = adminId; }

    public String getAdminName() { return adminName; }
    public void setAdminName(String adminName) { this.adminName = adminName; }

    public AdStatusEnum getDecision() { return decision; }
    public void setDecision(AdStatusEnum decision) { this.decision = decision; }

    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }

    public LocalDateTime getReviewedAt() { return reviewedAt; }
    public void setReviewedAt(LocalDateTime reviewedAt) { this.reviewedAt = reviewedAt; }
}