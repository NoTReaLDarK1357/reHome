package ir.aut.ce.ap.classified_ad_backend.dto.response;

public class ImageUploadResponse {

    private Long id;
    private String imagePath;

    public ImageUploadResponse(Long id, String imagePath) {
        this.id = id;
        this.imagePath = imagePath;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
}