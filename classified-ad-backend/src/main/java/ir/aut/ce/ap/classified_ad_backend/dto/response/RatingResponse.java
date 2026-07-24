package ir.aut.ce.ap.classified_ad_backend.dto.response;

import ir.aut.ce.ap.classified_ad_backend.entity.RatingEntity;

import java.time.LocalDateTime;

public class RatingResponse {

    private Long id;
    private Integer score;
    private String comment;
    private String sellerName;
    private String buyerName;
    private String advertisementTitle;
    private LocalDateTime createdAt;

    public RatingResponse(RatingEntity entity) {
        this.id = entity.getId();
        this.score = entity.getScore();
        this.comment = entity.getComment();
        this.sellerName = entity.getSeller().getFullName();
        this.buyerName = entity.getBuyer().getFullName();
        this.advertisementTitle = entity.getAdvertisement().getTitle();
        this.createdAt = entity.getCreatedAt();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public String getSellerName() { return sellerName; }
    public void setSellerName(String sellerName) { this.sellerName = sellerName; }

    public String getBuyerName() { return buyerName; }
    public void setBuyerName(String buyerName) { this.buyerName = buyerName; }

    public String getAdvertisementTitle() { return advertisementTitle; }
    public void setAdvertisementTitle(String advertisementTitle) { this.advertisementTitle = advertisementTitle; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}