package ir.aut.ce.ap.frontend.controller;

import ir.aut.ce.ap.frontend.exception.ApiException;
import ir.aut.ce.ap.frontend.model.Rating;
import ir.aut.ce.ap.frontend.service.RatingService;
import ir.aut.ce.ap.frontend.util.AlertUtil; // *** اضافه شد ***
import ir.aut.ce.ap.frontend.util.NavigationContext;
import ir.aut.ce.ap.frontend.util.SceneSwitcher;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class RatingController implements Initializable {

    @FXML private BorderPane ratingRoot; // اضافه شده برای انیمیشن
    @FXML private ComboBox<Integer> scoreComboBox;
    @FXML private TextArea commentArea;
    @FXML private VBox existingRatingsBox;

    private final RatingService ratingService = new RatingService();

    private Long adId;
    private Long sellerId;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // ===== انیمیشن ورود صفحه (Fade-in + Slide-up) =====
        ratingRoot.setOpacity(0);
        ratingRoot.setTranslateY(30);

        Timeline entranceTimeline = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(ratingRoot.opacityProperty(), 0),
                        new KeyValue(ratingRoot.translateYProperty(), 30)
                ),
                new KeyFrame(Duration.millis(600),
                        new KeyValue(ratingRoot.opacityProperty(), 1),
                        new KeyValue(ratingRoot.translateYProperty(), 0)
                )
        );
        entranceTimeline.play();

        // ===== منطق اصلی =====
        adId = NavigationContext.getSelectedAdId();
        sellerId = NavigationContext.getSelectedSellerId();

        scoreComboBox.getItems().setAll(1, 2, 3, 4, 5);
        scoreComboBox.setValue(5);

        loadExistingRatings();
    }

    private void loadExistingRatings() {
        if (sellerId == null) {
            return;
        }
        try {
            List<Rating> ratings = ratingService.getRatingsBySeller(sellerId);
            existingRatingsBox.getChildren().clear();

            for (Rating rating : ratings) {
                Label line = new Label(rating.getBuyerName() + " - " + rating.getScore() + "/5 ("
                        + rating.getAdvertisementTitle() + "): "
                        + (rating.getComment() != null ? rating.getComment() : ""));
                line.getStyleClass().add("ad-meta"); // استایل متن سفید شفاف
                line.setWrapText(true);
                existingRatingsBox.getChildren().add(line);
            }
        } catch (ApiException e) {
            AlertUtil.showError(e.getMessage());
        }
    }

    @FXML
    private void onSubmitClicked() {
        if (adId == null || scoreComboBox.getValue() == null) {
            AlertUtil.showWarning("Please select a score.");
            return;
        }

        try {
            ratingService.createRating(scoreComboBox.getValue(), commentArea.getText(), adId);
            AlertUtil.showInfo("Rating submitted successfully.");
            SceneSwitcher.switchTo("ad_detail.fxml");
        } catch (ApiException e) {
            AlertUtil.showError(e.getMessage());
        }
    }

    @FXML
    private void onBackClicked() {
        SceneSwitcher.switchTo("ad_detail.fxml");
    }
}