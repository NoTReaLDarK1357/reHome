package ir.aut.ce.ap.frontend.model;

public class RatingRequest {

    private Integer score;
    private String comment;
    private Long advertisementId;

    public RatingRequest() {}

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