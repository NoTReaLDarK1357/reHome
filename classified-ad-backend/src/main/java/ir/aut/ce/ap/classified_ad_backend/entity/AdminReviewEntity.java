package ir.aut.ce.ap.classified_ad_backend.entity;

import ir.aut.ce.ap.classified_ad_backend.entity.enums.AdStatusEnum;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "admin_reviews")
public class AdminReviewEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "advertisement_id", nullable = false)
    private AdvertisementEntity advertisement;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admin_id", nullable = false)
    private UserEntity admin;

    @Enumerated(EnumType.STRING)
    @Column(name = "decision", nullable = false)
    private AdStatusEnum decision;

    @Column(name = "rejection_reason", length = 500)
    private String rejectionReason;

    @CreationTimestamp
    @Column(name = "reviewed_at", updatable = false)
    private LocalDateTime reviewedAt;

    // ==================== Constructors ====================
    public AdminReviewEntity() {}

    public AdminReviewEntity(AdvertisementEntity advertisement, UserEntity admin,
                             AdStatusEnum decision, String rejectionReason) {
        this.advertisement = advertisement;
        this.admin = admin;
        this.decision = decision;
        this.rejectionReason = rejectionReason;
    }

    // ==================== Getters and Setters ====================
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public AdvertisementEntity getAdvertisement() { return advertisement; }
    public void setAdvertisement(AdvertisementEntity advertisement) { this.advertisement = advertisement; }

    public UserEntity getAdmin() { return admin; }
    public void setAdmin(UserEntity admin) { this.admin = admin; }

    public AdStatusEnum getDecision() { return decision; }
    public void setDecision(AdStatusEnum decision) { this.decision = decision; }

    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }

    public LocalDateTime getReviewedAt() { return reviewedAt; }
}