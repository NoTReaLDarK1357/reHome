package ir.aut.ce.ap.frontend.controller;

import ir.aut.ce.ap.frontend.exception.ApiException;
import ir.aut.ce.ap.frontend.model.Rating;
import ir.aut.ce.ap.frontend.service.RatingService;
import ir.aut.ce.ap.frontend.util.SceneSwitcher;
import ir.aut.ce.ap.frontend.util.SessionManager;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;

public class MyRatingsController implements Initializable {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("MMM d, yyyy");

    @FXML
    private BorderPane myRatingsRoot;

    @FXML
    private Label averageRatingLabel;

    @FXML
    private Label ratingCountLabel;

    @FXML
    private VBox ratingsContainer;

    @FXML
    private Label emptyStateLabel;

    private final RatingService ratingService = new RatingService();

    @Override
    public void initialize(URL location, ResourceBundle resources) {

        myRatingsRoot.setOpacity(0);
        myRatingsRoot.setTranslateY(20);

        Timeline entranceTimeline = new Timeline(
                new KeyFrame(
                        Duration.ZERO,
                        new KeyValue(myRatingsRoot.opacityProperty(), 0),
                        new KeyValue(myRatingsRoot.translateYProperty(), 20)
                ),
                new KeyFrame(
                        Duration.millis(450),
                        new KeyValue(myRatingsRoot.opacityProperty(), 1),
                        new KeyValue(myRatingsRoot.translateYProperty(), 0)
                )
        );

        entranceTimeline.play();

        loadMyRatings();
    }

    private void loadMyRatings() {

        Long myUserId = SessionManager.getInstance().getUserId();

        if (myUserId == null) {
            return;
        }

        try {
            Double average = ratingService.getAverageRating(myUserId);

            double averageValue = average != null ? average : 0.0;

            averageRatingLabel.setText(
                    String.format("%.1f / 5", averageValue)
            );

            List<Rating> ratings =
                    ratingService.getRatingsBySeller(myUserId);

            ratingCountLabel.setText(
                    "Based on "
                            + ratings.size()
                            + (ratings.size() == 1
                            ? " rating"
                            : " ratings")
            );

            ratingsContainer.getChildren().clear();

            boolean isEmpty = ratings.isEmpty();

            emptyStateLabel.setVisible(isEmpty);
            emptyStateLabel.setManaged(isEmpty);

            for (Rating rating : ratings) {
                ratingsContainer.getChildren().add(
                        buildRatingCard(rating)
                );
            }

        } catch (ApiException e) {
            new Alert(
                    Alert.AlertType.ERROR,
                    e.getMessage()
            ).showAndWait();
        }
    }

    private VBox buildRatingCard(Rating rating) {

        String buyerName =
                rating.getBuyerName() != null
                        && !rating.getBuyerName().isBlank()
                        ? rating.getBuyerName()
                        : "Anonymous";

        Label initials = new Label(initialsOf(buyerName));
        initials.getStyleClass().add("rating-avatar-initials");

        VBox avatar = new VBox(initials);
        avatar.setAlignment(Pos.CENTER);
        avatar.getStyleClass().add("rating-avatar");

        Label buyerLabel = new Label(buyerName);
        buyerLabel.getStyleClass().add("rating-buyer-name");

        Label dateLabel = new Label(
                rating.getCreatedAt() != null
                        ? rating.getCreatedAt()
                        .format(DATE_FORMAT)
                        .toUpperCase()
                        : ""
        );

        dateLabel.getStyleClass().add("rating-date-label");

        VBox identityBox = new VBox(4, buyerLabel, dateLabel);
        identityBox.setMinWidth(145);
        identityBox.setPrefWidth(145);

        Label starsLabel = new Label(
                buildStars(rating.getScore())
        );

        starsLabel.getStyleClass().add("rating-stars-large");

        String advertisementTitle =
                rating.getAdvertisementTitle() != null
                        ? rating.getAdvertisementTitle()
                        : "—";

        Label adTitleLabel = new Label(
                "Ad: " + advertisementTitle
        );

        adTitleLabel.getStyleClass().add("rating-ad-title");

        String comment =
                rating.getComment() != null
                        && !rating.getComment().isBlank()
                        ? rating.getComment()
                        : "No written comment was left.";

        Label commentLabel = new Label(comment);
        commentLabel.setWrapText(true);
        commentLabel.getStyleClass().add("rating-comment");

        VBox reviewBox = new VBox(
                5,
                starsLabel,
                adTitleLabel,
                commentLabel
        );

        HBox.setHgrow(reviewBox, Priority.ALWAYS);

        HBox mainRow = new HBox(
                18,
                avatar,
                identityBox,
                reviewBox
        );

        mainRow.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(mainRow);
        card.getStyleClass().add("rating-review-card");

        return card;
    }

    private String initialsOf(String name) {

        String[] parts = name.trim().split("\\s+");

        StringBuilder result = new StringBuilder();

        for (String part : parts) {

            if (!part.isBlank()) {
                result.append(part.charAt(0));
            }

            if (result.length() == 2) {
                break;
            }
        }

        return result.isEmpty()
                ? "?"
                : result.toString().toUpperCase();
    }

    private String buildStars(Integer score) {

        int filled = score != null
                ? Math.max(0, Math.min(5, score))
                : 0;

        StringBuilder stars = new StringBuilder();

        for (int i = 0; i < 5; i++) {
            stars.append(i < filled ? '★' : '☆');
        }

        return stars.toString();
    }

    @FXML
    private void onBackClicked() {
        SceneSwitcher.switchTo("main.fxml");
    }
}