package ir.aut.ce.ap.frontend.controller;

import ir.aut.ce.ap.frontend.exception.ApiException;
import ir.aut.ce.ap.frontend.model.Advertisement;
import ir.aut.ce.ap.frontend.service.AdvertisementService;
import ir.aut.ce.ap.frontend.util.AlertUtil;
import ir.aut.ce.ap.frontend.util.NavigationContext;
import ir.aut.ce.ap.frontend.util.SceneSwitcher;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.Duration;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class MyAdsController implements Initializable {

    @FXML private BorderPane myAdsRoot;
    @FXML private ListView<Advertisement> myAdsListView;

    private final AdvertisementService advertisementService = new AdvertisementService();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // ===== انیمیشن ورود صفحه =====
        myAdsRoot.setOpacity(0);
        myAdsRoot.setTranslateY(30);

        Timeline entranceTimeline = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(myAdsRoot.opacityProperty(), 0),
                        new KeyValue(myAdsRoot.translateYProperty(), 30)
                ),
                new KeyFrame(Duration.millis(600),
                        new KeyValue(myAdsRoot.opacityProperty(), 1),
                        new KeyValue(myAdsRoot.translateYProperty(), 0)
                )
        );
        entranceTimeline.play();

        setupCellFactory();
        loadMyAds();
    }

    private void loadMyAds() {
        try {
            List<Advertisement> ads = advertisementService.getMyAds();
            myAdsListView.getItems().setAll(ads);
        } catch (ApiException e) {
            AlertUtil.showError(e.getMessage());
        }
    }

    private void setupCellFactory() {
        myAdsListView.setCellFactory(list -> new ListCell<>() {

            // المان‌های گرافیکی ثابت
            private final Label title = new Label();
            private final Label meta = new Label();
            private final Label statusBadge = new Label();
            private final Label rejectionLabel = new Label();
            private final Button soldButton = new Button("Mark as Sold");
            private final Button editButton = new Button("Edit");
            private final Button deleteButton = new Button("Delete");

            private final VBox textBox = new VBox(4, title, meta, rejectionLabel);
            private final Region spacer = new Region();
            private final HBox card = new HBox(16, textBox, spacer, statusBadge, soldButton, editButton, deleteButton);

            {
                title.getStyleClass().add("ad-title");
                meta.getStyleClass().add("ad-meta");

                rejectionLabel.getStyleClass().add("ad-meta");
                rejectionLabel.setStyle("-fx-text-fill: #F87171; -fx-font-weight: bold;");
                rejectionLabel.setVisible(false);
                rejectionLabel.setManaged(false);

                statusBadge.getStyleClass().add("ad-status-badge");

                soldButton.getStyleClass().add("btn-success");
                editButton.getStyleClass().add("btn-primary");
                deleteButton.getStyleClass().add("btn-danger");

                HBox.setHgrow(spacer, Priority.ALWAYS);
                card.getStyleClass().add("ad-card");
                card.setAlignment(Pos.CENTER_LEFT);
            }

            @Override
            protected void updateItem(Advertisement ad, boolean empty) {
                super.updateItem(ad, empty);

                if (empty || ad == null) {
                    setGraphic(null);
                    return;
                }

                title.setText(ad.getTitle());
                meta.setText(ad.getCategoryName() + " | " + ad.getCityName()
                        + " | " + String.format("%,.0f Toman", ad.getPrice()));
                statusBadge.setText(ad.getStatus());

                // نمایش دلیل رد در صورت رد شدن آگهی
                if ("REJECTED".equalsIgnoreCase(ad.getStatus()) && ad.getRejectionReason() != null && !ad.getRejectionReason().isBlank()) {
                    rejectionLabel.setText("🚫 Rejection reason: " + ad.getRejectionReason());
                    rejectionLabel.setVisible(true);
                    rejectionLabel.setManaged(true);
                } else {
                    rejectionLabel.setText("");
                    rejectionLabel.setVisible(false);
                    rejectionLabel.setManaged(false);
                }

                soldButton.setVisible("ACTIVE".equalsIgnoreCase(ad.getStatus()));
                soldButton.setOnAction(e -> onSoldClicked(ad));
                editButton.setOnAction(e -> onEditClicked(ad));
                deleteButton.setOnAction(e -> onDeleteClicked(ad));

                setGraphic(card);
            }
        });
    }

    // ===== متدهای منطقی با دیالوگ‌های تیره =====

    private void onSoldClicked(Advertisement ad) {
        // *** جایگزینی با AlertUtil ***
        AlertUtil.showConfirmation(
                "Are you sure you want to mark \"" + ad.getTitle() + "\" as SOLD?",
                () -> {
                    try {
                        advertisementService.changeAdStatusToSold(ad.getId());
                        loadMyAds();
                    } catch (ApiException e) {
                        AlertUtil.showError(e.getMessage());
                    }
                }
        );
    }

    private void onEditClicked(Advertisement ad) {
        NavigationContext.setSelectedAdId(ad.getId());
        SceneSwitcher.switchTo("edit_ad.fxml");
    }

    private void onDeleteClicked(Advertisement ad) {
        // *** جایگزینی با AlertUtil ***
        AlertUtil.showConfirmation(
                "Delete \"" + ad.getTitle() + "\"? This cannot be undone.",
                () -> {
                    try {
                        advertisementService.deleteAd(ad.getId());
                        myAdsListView.getItems().remove(ad);
                    } catch (ApiException e) {
                        AlertUtil.showError(e.getMessage());
                    }
                }
        );
    }

    @FXML
    private void onBackClicked() {
        SceneSwitcher.switchTo("main.fxml");
    }
}