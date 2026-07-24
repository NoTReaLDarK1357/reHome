package ir.aut.ce.ap.classified_ad_backend.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class RatingRequest {

    @NotNull(message = "Score is required")
    @Min(value = 1, message = "Score must be at least 1")
    @Max(value = 5, message = "Score must be at most 5")
    private Integer score;

    @Size(max = 500, message = "Comment must be less than 500 characters")
    private String comment;

    @NotNull(message = "Advertisement ID is required")
    private Long advertisementId;

    public RatingRequest() {
    }

    public RatingRequest(Integer score, String comment, Long advertisementId) {
        this.score = score;
        this.comment = comment;
        this.advertisementId = advertisementId;
    }

    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public Long getAdvertisementId() { return advertisementId; }
    public void setAdvertisementId(Long advertisementId) { this.advertisementId = advertisementId; }
}