package ir.aut.ce.ap.frontend.controller;

import ir.aut.ce.ap.frontend.exception.ApiException;
import ir.aut.ce.ap.frontend.model.Advertisement;
import ir.aut.ce.ap.frontend.service.FavoriteService;
import ir.aut.ce.ap.frontend.util.NavigationContext;
import ir.aut.ce.ap.frontend.util.SceneSwitcher;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.util.Duration;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class FavoritesController implements Initializable {

    @FXML private BorderPane favoritesRoot; // اضافه شده برای انیمیشن
    @FXML private ListView<Advertisement> favoritesListView;

    private final FavoriteService favoriteService = new FavoriteService();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // ===== انیمیشن ورود صفحه (Fade-in + Slide-up) =====
        favoritesRoot.setOpacity(0);
        favoritesRoot.setTranslateY(30);

        Timeline entranceTimeline = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(favoritesRoot.opacityProperty(), 0),
                        new KeyValue(favoritesRoot.translateYProperty(), 30)
                ),
                new KeyFrame(Duration.millis(600),
                        new KeyValue(favoritesRoot.opacityProperty(), 1),
                        new KeyValue(favoritesRoot.translateYProperty(), 0)
                )
        );
        entranceTimeline.play();

        // ===== منطق اصلی =====
        setupCellFactory();
        loadFavorites();
    }

    private void loadFavorites() {
        try {
            List<Advertisement> favorites = favoriteService.getUserFavorites();
            favoritesListView.getItems().setAll(favorites);
        } catch (ApiException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
        }
    }

    private void setupCellFactory() {
        favoritesListView.setCellFactory(list -> new ListCell<>() {

            private final ImageView imageView = new ImageView();
            private final Label title = new Label();
            private final Label price = new Label();
            private final Label meta = new Label();
            private final Button removeButton = new Button("Remove");

            {
                imageView.setFitWidth(90);
                imageView.setFitHeight(90);
                imageView.setPreserveRatio(false);
                imageView.getStyleClass().add("ad-thumbnail");

                title.getStyleClass().add("ad-title");
                price.getStyleClass().add("ad-price");
                meta.getStyleClass().add("ad-meta");

                // *** تغییر کلاس دکمه به استایل حذف (قرمز) استاندارد پروژه ***
                removeButton.getStyleClass().add("btn-danger");
            }

            @Override
            protected void updateItem(Advertisement ad, boolean empty) {
                super.updateItem(ad, empty);
                if (empty || ad == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }

                if (ad.getMainImagePath() != null && !ad.getMainImagePath().isBlank()) {
                    try {
                        imageView.setImage(new Image(ad.getMainImagePath(), 90, 90, false, true, true));
                    } catch (Exception e) {
                        imageView.setImage(null);
                    }
                }

                title.setText(ad.getTitle());
                price.setText(String.format("%,.0f Toman", ad.getPrice()));
                meta.setText(ad.getCategoryName() + "  |  " + ad.getCityName());

                removeButton.setOnAction(e -> onRemoveClicked(ad));

                VBox textBox = new VBox(6, title, price, meta);
                HBox card = new HBox(16, imageView, textBox, spacer(), removeButton);
                card.getStyleClass().add("ad-card");
                card.setAlignment(Pos.CENTER_LEFT);

                // کلیک روی کارت برای رفتن به جزئیات آگهی
                card.setOnMouseClicked(e -> {
                    NavigationContext.setSelectedAdId(ad.getId());
                    SceneSwitcher.switchTo("ad_detail.fxml");
                });

                setGraphic(card);
                setText(null);
            }

            private Region spacer() {
                Region r = new Region();
                HBox.setHgrow(r, Priority.ALWAYS);
                return r;
            }
        });
    }

    private void onRemoveClicked(Advertisement ad) {
        try {
            favoriteService.removeFavorite(ad.getId());
            favoritesListView.getItems().remove(ad);
        } catch (ApiException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
        }
    }

    @FXML
    private void onBackClicked() {
        SceneSwitcher.switchTo("main.fxml");
    }
}