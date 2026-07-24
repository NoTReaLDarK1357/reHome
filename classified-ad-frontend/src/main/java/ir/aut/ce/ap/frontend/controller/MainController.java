package ir.aut.ce.ap.frontend.controller;

import ir.aut.ce.ap.frontend.exception.ApiException;
import ir.aut.ce.ap.frontend.model.*;
import ir.aut.ce.ap.frontend.service.AdvertisementService;
import ir.aut.ce.ap.frontend.service.FavoriteService;
import ir.aut.ce.ap.frontend.service.UserService;
import ir.aut.ce.ap.frontend.util.AlertUtil;
import ir.aut.ce.ap.frontend.util.NavigationContext;
import ir.aut.ce.ap.frontend.util.SceneSwitcher;
import ir.aut.ce.ap.frontend.util.SessionManager;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.net.URL;
import java.util.*;
import java.util.ResourceBundle;

public class MainController implements Initializable {

    private static final String BASE_URL = "http://localhost:8080";
    private static final double CARD_IMAGE_SIZE = 220;

    @FXML private FlowPane adFlowPane;
    @FXML private ComboBox<String> sortComboBox;

    private final UserService userService = new UserService();
    private final AdvertisementService advertisementService = new AdvertisementService();
    private final FavoriteService favoriteService = new FavoriteService();

    private List<Advertisement> currentAds;
    private final Set<Long> favoriteAdIds = new HashSet<>();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // ===== انیمیشن ورود صفحه =====
        adFlowPane.setOpacity(0);
        adFlowPane.setTranslateY(30);

        Timeline entranceTimeline = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(adFlowPane.opacityProperty(), 0),
                        new KeyValue(adFlowPane.translateYProperty(), 30)
                ),
                new KeyFrame(Duration.millis(600),
                        new KeyValue(adFlowPane.opacityProperty(), 1),
                        new KeyValue(adFlowPane.translateYProperty(), 0)
                )
        );
        entranceTimeline.play();

        // ===== منطق اصلی =====
        loadFavoriteIds();
        setupSortComboBox();
        loadAds();
    }

    private void loadFavoriteIds() {
        try {
            List<Advertisement> favorites = favoriteService.getUserFavorites();
            favoriteAdIds.clear();
            for (Advertisement fav : favorites) {
                favoriteAdIds.add(fav.getId());
            }
        } catch (ApiException e) {
            // نادیده گرفته می‌شود
        }
    }

    private void loadAds() {
        try {
            currentAds = advertisementService.getAllActiveAds();
            sortAds();
        } catch (ApiException e) {
            AlertUtil.showError(e.getMessage());
        }
    }

    // *** متدهای مرتب‌سازی - با اضافه شدن Seller Rating ***
    private void setupSortComboBox() {
        sortComboBox.getItems().setAll(
                "Newest First",
                "Price: Low to High",
                "Price: High to Low",
                "Seller Rating: High to Low"   // *** گزینه جدید ***
        );
        sortComboBox.setValue("Newest First");
        sortComboBox.valueProperty().addListener((obs, oldVal, newVal) -> sortAds());
    }

    private void sortAds() {
        if (currentAds == null) return;
        String selected = sortComboBox.getValue();
        if (selected == null) selected = "Newest First";

        Comparator<Advertisement> comparator;
        switch (selected) {
            case "Price: Low to High":
                comparator = Comparator.comparing(Advertisement::getPrice,
                        Comparator.nullsLast(Comparator.naturalOrder()));
                break;
            case "Price: High to Low":
                comparator = Comparator.comparing(Advertisement::getPrice,
                        Comparator.nullsLast(Comparator.naturalOrder())).reversed();
                break;
            case "Seller Rating: High to Low":
                // *** مرتب‌سازی بر اساس امتیاز فروشنده ***
                comparator = Comparator.comparing(
                        (Advertisement ad) -> ad.getSellerAverageRating() != null
                                ? ad.getSellerAverageRating() : 0.0,
                        Comparator.nullsLast(Comparator.naturalOrder())
                ).reversed();
                break;
            default:
                comparator = Comparator.comparing(Advertisement::getCreatedAt,
                        Comparator.nullsLast(Comparator.naturalOrder())).reversed();
                break;
        }

        currentAds.sort(comparator);
        renderAdGrid();
    }
    // ********************************************************

    private void renderAdGrid() {
        adFlowPane.getChildren().clear();
        if (currentAds == null) return;

        for (Advertisement ad : currentAds) {
            adFlowPane.getChildren().add(buildAdCard(ad));
        }
    }

    private VBox buildAdCard(Advertisement ad) {
        ImageView imageView = new ImageView();
        imageView.setFitWidth(CARD_IMAGE_SIZE);
        imageView.setFitHeight(CARD_IMAGE_SIZE);
        imageView.setPreserveRatio(false);

        Rectangle clip = new Rectangle(CARD_IMAGE_SIZE, CARD_IMAGE_SIZE);
        clip.setArcWidth(18);
        clip.setArcHeight(18);
        imageView.setClip(clip);

        String fullImageUrl = buildFullImageUrl(ad.getMainImagePath());
        try {
            imageView.setImage(fullImageUrl != null
                    ? new Image(fullImageUrl, CARD_IMAGE_SIZE, CARD_IMAGE_SIZE, false, true, true)
                    : createFallbackImage(CARD_IMAGE_SIZE, CARD_IMAGE_SIZE));
        } catch (Exception e) {
            imageView.setImage(createFallbackImage(CARD_IMAGE_SIZE, CARD_IMAGE_SIZE));
        }

        boolean isFavorite = favoriteAdIds.contains(ad.getId());
        Button heartButton = new Button(isFavorite ? "\u2764" : "\u2661");
        heartButton.getStyleClass().add(isFavorite ? "favorite-heart-btn-active" : "favorite-heart-btn");
        heartButton.setOnAction(e -> {
            e.consume();
            toggleFavorite(ad, heartButton);
        });

        StackPane imageContainer = new StackPane(imageView, heartButton);
        imageContainer.getStyleClass().add("square-card-image-container");
        StackPane.setAlignment(heartButton, javafx.geometry.Pos.TOP_RIGHT);
        StackPane.setMargin(heartButton, new javafx.geometry.Insets(8));

        Label titleLabel = new Label(ad.getTitle());
        titleLabel.getStyleClass().add("ad-title");
        titleLabel.setWrapText(true);
        titleLabel.setMaxWidth(CARD_IMAGE_SIZE);

        Label priceLabel = new Label(String.format("%,.0f Toman", ad.getPrice()));
        priceLabel.getStyleClass().add("ad-price");

        Label metaLabel = new Label(ad.getCityName());
        metaLabel.getStyleClass().add("ad-meta");

        Label ratingLabel = new Label(buildRatingText(ad.getAverageRating()));
        ratingLabel.getStyleClass().add("rating-stars");

        // *** اصلاح مهم: خواندن از sellerAverageRating به جای averageRating آگهی ***
        Double ratingToShow = ad.getSellerAverageRating();
        if (ratingToShow == null) ratingToShow = 0.0;
        Label sellerRatingLabel = new Label(String.format("👤 %.1f ★", ratingToShow));
        sellerRatingLabel.getStyleClass().add("ad-meta");
        sellerRatingLabel.setTextFill(Color.web("#CE93D8"));

        VBox card = new VBox(6, imageContainer, titleLabel, priceLabel, metaLabel, ratingLabel, sellerRatingLabel);
        card.getStyleClass().add("square-ad-card");
        card.setMaxWidth(CARD_IMAGE_SIZE + 28);
        card.setOnMouseClicked(e -> {
            NavigationContext.setSelectedAdId(ad.getId());
            SceneSwitcher.switchTo("ad_detail.fxml");
        });

        return card;
    }

    private String buildRatingText(Double averageRating) {
        int filled = averageRating != null ? (int) Math.round(averageRating) : 0;
        filled = Math.max(0, Math.min(5, filled));

        StringBuilder stars = new StringBuilder();
        for (int i = 0; i < 5; i++) {
            stars.append(i < filled ? '\u2605' : '\u2606');
        }

        String numeric = averageRating != null ? String.format(" %.1f", averageRating) : " No ratings";
        return stars + numeric;
    }

    private void toggleFavorite(Advertisement ad, Button heartButton) {
        try {
            boolean isFavorite = favoriteAdIds.contains(ad.getId());
            if (isFavorite) {
                favoriteService.removeFavorite(ad.getId());
                favoriteAdIds.remove(ad.getId());
                heartButton.setText("\u2661");
                heartButton.getStyleClass().remove("favorite-heart-btn-active");
                heartButton.getStyleClass().add("favorite-heart-btn");
            } else {
                favoriteService.addFavorite(ad.getId());
                favoriteAdIds.add(ad.getId());
                heartButton.setText("\u2764");
                heartButton.getStyleClass().remove("favorite-heart-btn");
                heartButton.getStyleClass().add("favorite-heart-btn-active");
            }
        } catch (ApiException e) {
            AlertUtil.showError(e.getMessage());
        }
    }

    private String buildFullImageUrl(String path) {
        if (path == null || path.isBlank()) return null;
        if (path.startsWith("http://") || path.startsWith("https://")) return path;
        if (!path.startsWith("/uploads")) {
            path = "/uploads/images/" + path.replace("\\", "/");
        }
        return BASE_URL + path;
    }

    private Image createFallbackImage(double width, double height) {
        WritableImage img = new WritableImage((int) width, (int) height);
        PixelWriter pw = img.getPixelWriter();
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                pw.setColor(x, y, Color.LIGHTGRAY);
            }
        }
        return img;
    }
}
