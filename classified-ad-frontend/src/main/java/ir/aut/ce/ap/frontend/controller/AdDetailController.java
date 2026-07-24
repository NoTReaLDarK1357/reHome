package ir.aut.ce.ap.frontend.controller;

import ir.aut.ce.ap.frontend.exception.ApiException;
import ir.aut.ce.ap.frontend.model.AdDetail;
import ir.aut.ce.ap.frontend.model.Conversation;
import ir.aut.ce.ap.frontend.service.AdvertisementService;
import ir.aut.ce.ap.frontend.service.ConversationService;
import ir.aut.ce.ap.frontend.service.FavoriteService;
import ir.aut.ce.ap.frontend.util.AlertUtil; // *** اضافه شد ***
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
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.util.Duration;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class AdDetailController implements Initializable {

    private static final String BASE_URL = "http://localhost:8080";

    @FXML private BorderPane adDetailRoot;
    @FXML private ImageView mainImageView;
    @FXML private HBox thumbnailStrip;
    @FXML private Label titleLabel;
    @FXML private Label priceLabel;
    @FXML private Label statusLabel;
    @FXML private Label categoryLabel;
    @FXML private Label subCategoryLabel;
    @FXML private Label cityLabel;
    @FXML private Label sellerLabel;
    @FXML private Label ratingLabel;
    @FXML private Label descriptionLabel;
    @FXML private Button favoriteButton;
    @FXML private Button messageSellerButton;
    @FXML private Button rateSellerButton;
    @FXML private Button editAdButton;

    private Long currentSellerId;
    private Long currentAdId;

    private final AdvertisementService advertisementService = new AdvertisementService();
    private final FavoriteService favoriteService = new FavoriteService();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        adDetailRoot.setOpacity(0);
        adDetailRoot.setTranslateY(30);

        Timeline entranceTimeline = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(adDetailRoot.opacityProperty(), 0),
                        new KeyValue(adDetailRoot.translateYProperty(), 30)
                ),
                new KeyFrame(Duration.millis(600),
                        new KeyValue(adDetailRoot.opacityProperty(), 1),
                        new KeyValue(adDetailRoot.translateYProperty(), 0)
                )
        );
        entranceTimeline.play();

        Long adId = NavigationContext.getSelectedAdId();
        if (adId == null) {
            AlertUtil.showError("No ad selected.");
            return;
        }
        loadAdDetail(adId);
    }

    private void loadAdDetail(Long adId) {
        try {
            AdDetail ad = advertisementService.getAdById(adId);

            currentAdId = ad.getId();
            if (ad.getSellerInfo() != null) {
                currentSellerId = ad.getSellerInfo().getId();
            }

            updateFavoriteButton();

            titleLabel.setText(ad.getTitle() != null ? ad.getTitle() : "");

            Double price = ad.getPrice();
            priceLabel.setText(price != null ? String.format("%,.0f Toman", price) : "");

            statusLabel.setText(ad.getStatus() != null ? ad.getStatus() : "");

            // دسته‌بندی
            String categoryName = ad.getCategoryName();
            categoryLabel.setText(categoryName != null ? categoryName : "");

            // ساب‌کتگوری
            String subCategoryName = ad.getSubCategoryName();
            if (subCategoryName != null && !subCategoryName.isEmpty()) {
                subCategoryLabel.setText("> " + subCategoryName);
                subCategoryLabel.setVisible(true);
                subCategoryLabel.setManaged(true);
            } else {
                subCategoryLabel.setText("");
                subCategoryLabel.setVisible(false);
                subCategoryLabel.setManaged(false);
            }

            // شهر
            String cityName = ad.getCityName();
            if (cityName != null && !cityName.isEmpty()) {
                cityLabel.setText("| " + cityName);
            } else {
                cityLabel.setText("");
            }

            descriptionLabel.setText(ad.getDescription() != null ? ad.getDescription() : "");

            if (ad.getSellerInfo() != null && ad.getSellerInfo().getUserName() != null) {
                sellerLabel.setText(ad.getSellerInfo().getUserName());
            } else {
                sellerLabel.setText("Unknown");
            }

            ratingLabel.setText(ad.getAverageRating() != null
                    ? String.format("%.1f / 5", ad.getAverageRating())
                    : "No ratings yet");

            setupImages(ad.getImages());
            setupOwnerActions();

        } catch (ApiException e) {
            AlertUtil.showError(e.getMessage());
        }
    }

    private void setupOwnerActions() {
        Long myUserId = SessionManager.getInstance().getUserId();
        boolean isOwner = myUserId != null && myUserId.equals(currentSellerId);

        messageSellerButton.setVisible(!isOwner);
        messageSellerButton.setManaged(!isOwner);

        rateSellerButton.setVisible(!isOwner);
        rateSellerButton.setManaged(!isOwner);

        editAdButton.setVisible(isOwner);
        editAdButton.setManaged(isOwner);
    }

    private void setupImages(java.util.List<String> images) {
        thumbnailStrip.getChildren().clear();

        if (images == null || images.isEmpty()) {
            mainImageView.setImage(createFallbackImage(400, 400));
            return;
        }

        mainImageView.setImage(loadImageSafely(images.get(0)));

        for (String imagePath : images) {
            ImageView thumb = new ImageView(loadImageSafely(imagePath));
            thumb.setFitWidth(70);
            thumb.setFitHeight(70);
            thumb.getStyleClass().add("ad-thumbnail-small");
            thumb.setOnMouseClicked(e -> mainImageView.setImage(loadImageSafely(imagePath)));
            thumbnailStrip.getChildren().add(thumb);
        }
    }

    private Image loadImageSafely(String path) {
        try {
            if (path == null || path.isBlank()) return createFallbackImage(400, 400);
            String fullUrl = buildFullImageUrl(path);
            return new Image(fullUrl, 400, 400, true, true, true);
        } catch (Exception e) {
            return createFallbackImage(400, 400);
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
        WritableImage img = new WritableImage((int)width, (int)height);
        PixelWriter pw = img.getPixelWriter();
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                pw.setColor(x, y, Color.LIGHTGRAY);
            }
        }
        return img;
    }

    private void updateFavoriteButton() {
        boolean isFav = favoriteService.isFavorite(currentAdId);
        favoriteButton.setText(isFav ? "Remove from Favorites" : "Add to Favorites");
    }

    @FXML private void onFavoriteClicked() {
        try {
            boolean isFav = favoriteService.isFavorite(currentAdId);
            if (isFav) favoriteService.removeFavorite(currentAdId);
            else favoriteService.addFavorite(currentAdId);
            updateFavoriteButton();
        } catch (ApiException e) {
            AlertUtil.showError(e.getMessage());
        }
    }

    @FXML private void onMessageSellerClicked() {
        ConversationService conversationService = new ConversationService();
        try {
            List<Conversation> existing = conversationService.getUserConversations();
            Conversation existingForThisAd = existing.stream()
                    .filter(c -> c.getAdvertisementId().equals(currentAdId))
                    .findFirst().orElse(null);
            if (existingForThisAd != null) {
                NavigationContext.setSelectedConversationId(existingForThisAd.getId());
                SceneSwitcher.switchTo("chat.fxml");
                return;
            }
        } catch (ApiException e) {
            AlertUtil.showError(e.getMessage());
            return;
        }

        // *** جایگزینی TextInputDialog با AlertUtil ***
        AlertUtil.showInputDialog(
                "Message Seller",
                "Send a message about \"" + titleLabel.getText() + "\"",
                "Message:",
                firstMessage -> {
                    if (firstMessage.isBlank()) return;
                    try {
                        Conversation conversation = conversationService.startConversation(currentAdId, firstMessage);
                        NavigationContext.setSelectedConversationId(conversation.getId());
                        SceneSwitcher.switchTo("chat.fxml");
                    } catch (ApiException e) {
                        AlertUtil.showError(e.getMessage());
                    }
                }
        );
    }

    @FXML private void onRateSellerClicked() {
        if (currentSellerId == null) {
            AlertUtil.showWarning("Seller information not available.");
            return;
        }
        NavigationContext.setSelectedAdId(currentAdId);
        NavigationContext.setSelectedSellerId(currentSellerId);
        SceneSwitcher.switchTo("rating.fxml");
    }

    @FXML private void onEditAdClicked() {
        NavigationContext.setSelectedAdId(currentAdId);
        SceneSwitcher.switchTo("edit_ad.fxml");
    }

    @FXML private void onBackClicked() {
        SceneSwitcher.switchTo("main.fxml");
    }
}