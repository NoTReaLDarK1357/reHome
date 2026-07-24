package ir.aut.ce.ap.classified_ad_backend.dto.response;

import ir.aut.ce.ap.classified_ad_backend.entity.CategoryEntity;

public class CategoryResponse {

    private Long id;
    private String name;
    private String description;
    private Long parentCategoryId;
    private String parentCategoryName; // برای نمایش نام والد (اختیاری)

    public CategoryResponse(CategoryEntity entity) {
        this.id = entity.getId();
        this.name = entity.getName();
        this.description = entity.getDescription();
        if (entity.getParentCategory() != null) {
            this.parentCategoryId = entity.getParentCategory().getId();
            this.parentCategoryName = entity.getParentCategory().getName();
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Long getParentCategoryId() { return parentCategoryId; }
    public void setParentCategoryId(Long parentCategoryId) { this.parentCategoryId = parentCategoryId; }
    public String getParentCategoryName() { return parentCategoryName; }
    public void setParentCategoryName(String parentCategoryName) { this.parentCategoryName = parentCategoryName; }
}