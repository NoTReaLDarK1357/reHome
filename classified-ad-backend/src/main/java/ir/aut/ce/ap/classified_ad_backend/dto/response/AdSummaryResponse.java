package ir.aut.ce.ap.classified_ad_backend.dto.response;

import ir.aut.ce.ap.classified_ad_backend.entity.AdvertisementEntity;
import ir.aut.ce.ap.classified_ad_backend.entity.enums.AdStatusEnum;

import java.time.LocalDateTime;

public class AdSummaryResponse {

    private Long id;
    private String title;
    private Double price;
    private String cityName;
    private String categoryName;
    private String subCategoryName;
    private AdStatusEnum status;
    private String mainImagePath;
    private LocalDateTime createdAt;
    private String rejectionReason;
    private Double sellerAverageRating;
    private Integer sellerRatingCount;

    public AdSummaryResponse(AdvertisementEntity entity, String mainImagePath) {
        this.id = entity.getId();
        this.title = entity.getTitle();
        this.price = entity.getPrice();
        this.cityName = entity.getCity().getName();
        this.categoryName = entity.getCategory().getName();
        this.subCategoryName = entity.getSubCategory() != null ? entity.getSubCategory().getName() : null;
        this.status = entity.getStatus();
        this.createdAt = entity.getCreatedAt();
        this.mainImagePath = mainImagePath;
        this.rejectionReason = entity.getRejectionReason();
        // *** مقداردهی امتیاز فروشنده ***
        if (entity.getOwner() != null) {
            this.sellerAverageRating = entity.getOwner().getAverageRating();
            this.sellerRatingCount = entity.getOwner().getRatingCount();
        } else {
            this.sellerAverageRating = 0.0;
            this.sellerRatingCount = 0;
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public String getCityName() { return cityName; }
    public void setCityName(String cityName) { this.cityName = cityName; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getSubCategoryName() { return subCategoryName; }
    public void setSubCategoryName(String subCategoryName) { this.subCategoryName = subCategoryName; }

    public AdStatusEnum getStatus() { return status; }
    public void setStatus(AdStatusEnum status) { this.status = status; }

    public String getMainImagePath() { return mainImagePath; }
    public void setMainImagePath(String mainImagePath) { this.mainImagePath = mainImagePath; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }

    // *** Getter و Setter جدید ***
    public Double getSellerAverageRating() { return sellerAverageRating; }
    public void setSellerAverageRating(Double sellerAverageRating) { this.sellerAverageRating = sellerAverageRating; }

    public Integer getSellerRatingCount() { return sellerRatingCount; }
    public void setSellerRatingCount(Integer sellerRatingCount) { this.sellerRatingCount = sellerRatingCount; }
}
