package ir.aut.ce.ap.classified_ad_backend.dto.response;

import ir.aut.ce.ap.classified_ad_backend.entity.AdvertisementEntity;
import ir.aut.ce.ap.classified_ad_backend.entity.enums.AdStatusEnum;

import java.time.LocalDateTime;
import java.util.List;

public class AdDetailResponse {

    private Long id;
    private String title;
    private String description;
    private Double price;
    private AdStatusEnum status;
    private String categoryName;
    private String subCategoryName;
    private String cityName;
    private UserResponse sellerInfo;
    private List<String> images;
    private Double averageRating;
    private LocalDateTime createdAt;

    public AdDetailResponse(AdvertisementEntity entity,
                            UserResponse sellerInfo,
                            Double averageRating,
                            List<String> images) {
        this.id = entity.getId();
        this.title = entity.getTitle();
        this.description = entity.getDescription();
        this.price = entity.getPrice();
        this.status = entity.getStatus();
        this.categoryName = entity.getCategory().getName();
        this.subCategoryName = entity.getSubCategory() != null ? entity.getSubCategory().getName() : null;
        this.cityName = entity.getCity().getName();
        this.sellerInfo = sellerInfo;
        this.averageRating = averageRating;
        this.createdAt = entity.getCreatedAt();
        this.images = images;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public AdStatusEnum getStatus() { return status; }
    public void setStatus(AdStatusEnum status) { this.status = status; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getSubCategoryName() { return subCategoryName; }
    public void setSubCategoryName(String subCategoryName) { this.subCategoryName = subCategoryName; }

    public String getCityName() { return cityName; }
    public void setCityName(String cityName) { this.cityName = cityName; }

    public UserResponse getSellerInfo() { return sellerInfo; }
    public void setSellerInfo(UserResponse sellerInfo) { this.sellerInfo = sellerInfo; }

    public List<String> getImages() { return images; }
    public void setImages(List<String> images) { this.images = images; }

    public Double getAverageRating() { return averageRating; }
    public void setAverageRating(Double averageRating) { this.averageRating = averageRating; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
