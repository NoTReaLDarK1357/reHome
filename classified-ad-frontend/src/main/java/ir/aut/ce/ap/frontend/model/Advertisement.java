package ir.aut.ce.ap.frontend.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Advertisement {

    private Long id;
    private String title;
    private Double price;
    private String categoryName;
    private String subCategoryName;
    private String cityName;
    private String status;
    private LocalDateTime createdAt;
    private String mainImagePath;
    private Double averageRating;
    private String rejectionReason;
    private Double sellerAverageRating;
    private Integer sellerRatingCount;

    public Advertisement() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getSubCategoryName() { return subCategoryName; }
    public void setSubCategoryName(String subCategoryName) { this.subCategoryName = subCategoryName; }

    public String getCityName() { return cityName; }
    public void setCityName(String cityName) { this.cityName = cityName; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getMainImagePath() { return mainImagePath; }
    public void setMainImagePath(String mainImagePath) { this.mainImagePath = mainImagePath; }

    public Double getAverageRating() { return averageRating; }
    public void setAverageRating(Double averageRating) { this.averageRating = averageRating; }

    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }

    // *** Getter و Setter جدید ***
    public Double getSellerAverageRating() { return sellerAverageRating; }
    public void setSellerAverageRating(Double sellerAverageRating) { this.sellerAverageRating = sellerAverageRating; }

    public Integer getSellerRatingCount() { return sellerRatingCount; }
    public void setSellerRatingCount(Integer sellerRatingCount) { this.sellerRatingCount = sellerRatingCount; }
}
