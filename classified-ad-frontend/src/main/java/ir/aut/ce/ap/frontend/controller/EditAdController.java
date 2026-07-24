package ir.aut.ce.ap.frontend.controller;

import ir.aut.ce.ap.frontend.exception.ApiException;
import ir.aut.ce.ap.frontend.model.AdDetail;
import ir.aut.ce.ap.frontend.model.AdEditRequest;
import ir.aut.ce.ap.frontend.model.Category;
import ir.aut.ce.ap.frontend.model.City;
import ir.aut.ce.ap.frontend.service.AdvertisementService;
import ir.aut.ce.ap.frontend.service.CategoryService;
import ir.aut.ce.ap.frontend.service.CityService;
import ir.aut.ce.ap.frontend.util.AlertUtil;
import ir.aut.ce.ap.frontend.util.NavigationContext;
import ir.aut.ce.ap.frontend.util.SceneSwitcher;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.util.Duration;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import javafx.scene.layout.VBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.Priority;

public class EditAdController implements Initializable {

    private static final String BASE_URL = "http://localhost:8080";

    @FXML private BorderPane editAdRoot;
    @FXML private TextField titleField;
    @FXML private TextArea descriptionArea;
    @FXML private TextField priceField;
    @FXML private ComboBox<Category> categoryComboBox;
    @FXML private ComboBox<Category> subcategoryComboBox;
    @FXML private ComboBox<City> cityComboBox;
    @FXML private VBox imagePreviewBox;

    private final CategoryService categoryService = new CategoryService();
    private final CityService cityService = new CityService();
    private final AdvertisementService advertisementService = new AdvertisementService();

    private Long adId;
    private final List<String> selectedImagePaths = new ArrayList<>();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // ===== انیمیشن ورود صفحه =====
        editAdRoot.setOpacity(0);
        editAdRoot.setTranslateY(30);

        Timeline entranceTimeline = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(editAdRoot.opacityProperty(), 0),
                        new KeyValue(editAdRoot.translateYProperty(), 30)
                ),
                new KeyFrame(Duration.millis(600),
                        new KeyValue(editAdRoot.opacityProperty(), 1),
                        new KeyValue(editAdRoot.translateYProperty(), 0)
                )
        );
        entranceTimeline.play();

        // ===== منطق اصلی =====
        adId = NavigationContext.getSelectedAdId();
        if (adId == null) {
            AlertUtil.showError("No ad selected.");
            return;
        }
        loadCategories();
        loadCities();
        setupCategoryChangeListener();
        loadAdData();
    }

    private void loadCategories() {
        try {
            List<Category> categories = categoryService.getAllCategories();
            List<Category> parentCategories = categories.stream()
                    .filter(c -> c.getParentCategoryId() == null)
                    .toList();
            categoryComboBox.getItems().setAll(parentCategories);
        } catch (ApiException e) {
            AlertUtil.showError(e.getMessage());
        }
    }

    private void loadCities() {
        try {
            List<City> cities = cityService.getAllCities();
            cityComboBox.getItems().setAll(cities);
        } catch (ApiException e) {
            AlertUtil.showError(e.getMessage());
        }
    }

    private void setupCategoryChangeListener() {
        categoryComboBox.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            subcategoryComboBox.getItems().clear();
            if (newVal != null) {
                loadSubcategories(newVal.getId());
            }
        });
    }

    private void loadSubcategories(Long parentId) {
        try {
            List<Category> subcategories = categoryService.getSubcategories(parentId);
            subcategoryComboBox.getItems().setAll(subcategories);
        } catch (ApiException e) {
            AlertUtil.showError("Error loading subcategories: " + e.getMessage());
        }
    }

    private void loadAdData() {
        try {
            AdDetail ad = advertisementService.getAdById(adId);

            titleField.setText(ad.getTitle());
            descriptionArea.setText(ad.getDescription());
            priceField.setText(ad.getPrice() != null ? String.valueOf(ad.getPrice()) : "");

            // پیدا کردن دسته‌بندی اصلی بر اساس نام
            categoryComboBox.getItems().stream()
                    .filter(c -> c.getName().equals(ad.getCategoryName()))
                    .findFirst()
                    .ifPresent(category -> {
                        categoryComboBox.setValue(category);
                        // بعد از ست کردن category، ساب‌کتگوری‌ها لود می‌شوند
                        // و سپس ساب‌کتگوری فعلی انتخاب می‌شود
                        if (ad.getSubCategoryName() != null) {
                            // کمی تاخیر برای اینکه ساب‌کتگوری‌ها لود شوند
                            javafx.application.Platform.runLater(() -> {
                                subcategoryComboBox.getItems().stream()
                                        .filter(sc -> sc.getName().equals(ad.getSubCategoryName()))
                                        .findFirst()
                                        .ifPresent(subcategoryComboBox::setValue);
                            });
                        }
                    });

            cityComboBox.getItems().stream()
                    .filter(c -> c.getName().equals(ad.getCityName()))
                    .findFirst()
                    .ifPresent(cityComboBox::setValue);

            if (ad.getImages() != null) {
                selectedImagePaths.clear();
                selectedImagePaths.addAll(ad.getImages());
                refreshImagePreviews();
            }

        } catch (ApiException e) {
            AlertUtil.showError(e.getMessage());
        }
    }

    @FXML
    private void onChooseImagesClicked() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg")
        );
        List<File> files = fileChooser.showOpenMultipleDialog(imagePreviewBox.getScene().getWindow());

        if (files == null || files.isEmpty()) return;

        for (File file : files) {
            selectedImagePaths.add(file.getAbsolutePath());
        }
        refreshImagePreviews();
    }

    private String buildFullImageUrl(String path) {
        if (path == null || path.isBlank()) return null;
        if (path.startsWith("http://") || path.startsWith("https://")) return path;
        if (!path.startsWith("/uploads")) {
            path = "/uploads/images/" + path.replace("\\", "/");
        }
        return BASE_URL + path;
    }

    private Node createImagePreviewNode(String imagePath) {

        String imageUrl;

        if (imagePath.startsWith("http") || imagePath.startsWith("/uploads")) {

            imageUrl = buildFullImageUrl(imagePath);

            if (imageUrl == null) {
                imageUrl = "https://via.placeholder.com/190x130?text=No+Image";
            }

        } else {

            File file = new File(imagePath);

            if (file.exists()) {
                imageUrl = file.toURI().toString();
            } else {
                imageUrl = "https://via.placeholder.com/190x130?text=No+Image";
            }
        }

        ImageView thumb = new ImageView(
                new Image(imageUrl, 190, 130, false, true, true)
        );

        thumb.setFitWidth(190);
        thumb.setFitHeight(130);
        thumb.setPreserveRatio(false);

        thumb.getStyleClass().add("upload-preview-image");

        Button deleteBtn = new Button("×");
        deleteBtn.getStyleClass().add("image-remove-btn");

        deleteBtn.setOnAction(e -> {
            selectedImagePaths.remove(imagePath);
            refreshImagePreviews();
        });

        StackPane previewCard = new StackPane();
        previewCard.getChildren().addAll(thumb, deleteBtn);

        previewCard.getStyleClass().add("upload-preview-card");

        StackPane.setAlignment(deleteBtn, Pos.TOP_RIGHT);
        StackPane.setMargin(deleteBtn, new Insets(7));

        return previewCard;
    }

    private void refreshImagePreviews() {

        imagePreviewBox.getChildren().clear();

        for (String path : selectedImagePaths) {
            imagePreviewBox.getChildren().add(
                    createImagePreviewNode(path)
            );
        }
    }

    private String uploadFileToServer(File file) throws IOException, InterruptedException {
        HttpClient client = HttpClient.newHttpClient();
        String boundary = "boundary-" + System.currentTimeMillis();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/uploads/upload"))
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .POST(ofMultipartFile(file, boundary))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() == 200) {
            return response.body();
        } else {
            throw new RuntimeException("خطا در آپلود فایل: " + response.body());
        }
    }

    private HttpRequest.BodyPublisher ofMultipartFile(File file, String boundary) {
        var byteArrays = new ArrayList<byte[]>();
        String fileName = file.getName();
        byte[] fileBytes;
        try {
            fileBytes = Files.readAllBytes(file.toPath());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        String partStart = "--" + boundary + "\r\n" +
                "Content-Disposition: form-data; name=\"file\"; filename=\"" + fileName + "\"\r\n" +
                "Content-Type: application/octet-stream\r\n\r\n";
        byteArrays.add(partStart.getBytes());
        byteArrays.add(fileBytes);
        byteArrays.add("\r\n".getBytes());

        String partEnd = "--" + boundary + "--\r\n";
        byteArrays.add(partEnd.getBytes());

        return HttpRequest.BodyPublishers.ofByteArrays(byteArrays);
    }

    @FXML
    private void onSubmitClicked() {
        if (titleField.getText().isBlank() || descriptionArea.getText().isBlank()
                || categoryComboBox.getValue() == null || cityComboBox.getValue() == null) {
            AlertUtil.showWarning("Please fill in all required fields.");
            return;
        }

        AdEditRequest request = new AdEditRequest();
        request.setTitle(titleField.getText());
        request.setDescription(descriptionArea.getText());
        request.setCategoryId(categoryComboBox.getValue().getId());
        request.setCityId(cityComboBox.getValue().getId());

        // ست کردن ساب‌کتگوری در صورت انتخاب
        if (subcategoryComboBox.getValue() != null) {
            request.setSubCategoryId(subcategoryComboBox.getValue().getId());
        }

        try {
            request.setPrice(priceField.getText().isBlank() ? null : Double.parseDouble(priceField.getText()));
        } catch (NumberFormatException e) {
            AlertUtil.showWarning("Price must be a number.");
            return;
        }

        try {
            List<String> finalPaths = new ArrayList<>();
            for (String path : selectedImagePaths) {
                if (path.startsWith("/") || path.startsWith("http")) {
                    finalPaths.add(path);
                } else {
                    File file = new File(path);
                    String uploadedName = uploadFileToServer(file);
                    finalPaths.add("/uploads/images/" + uploadedName);
                }
            }
            request.setImagePaths(finalPaths);

            advertisementService.updateAd(adId, request);
            AlertUtil.showInfo("Ad updated successfully.");
            SceneSwitcher.switchTo("my_ads.fxml");
        } catch (Exception e) {
            AlertUtil.showError("Error updating ad: " + e.getMessage());
        }
    }

    @FXML
    private void onCancelClicked() {
        SceneSwitcher.switchTo("my_ads.fxml");
    }
}
