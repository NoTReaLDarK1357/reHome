package ir.aut.ce.ap.frontend.controller;

import ir.aut.ce.ap.frontend.exception.ApiException;
import ir.aut.ce.ap.frontend.model.AdCreateRequest;
import ir.aut.ce.ap.frontend.model.Category;
import ir.aut.ce.ap.frontend.model.City;
import ir.aut.ce.ap.frontend.service.AdvertisementService;
import ir.aut.ce.ap.frontend.service.CategoryService;
import ir.aut.ce.ap.frontend.service.CityService;
import ir.aut.ce.ap.frontend.util.AlertUtil;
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

public class CreateAdController implements Initializable {

    @FXML private BorderPane createAdRoot;
    @FXML private TextField titleField;
    @FXML private TextArea descriptionArea;
    @FXML private TextField priceField;
    @FXML private ComboBox<Category> categoryComboBox;
    @FXML private ComboBox<Category> subcategoryComboBox;
    @FXML private ComboBox<City> cityComboBox;
    @FXML private VBox imagePreviewBox;
    @FXML private Button submitButton;

    private final CategoryService categoryService = new CategoryService();
    private final CityService cityService = new CityService();
    private final AdvertisementService advertisementService = new AdvertisementService();

    private final List<File> selectedFiles = new ArrayList<>();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // ===== انیمیشن ورود صفحه =====
        createAdRoot.setOpacity(0);
        createAdRoot.setTranslateY(30);

        Timeline entranceTimeline = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(createAdRoot.opacityProperty(), 0),
                        new KeyValue(createAdRoot.translateYProperty(), 30)
                ),
                new KeyFrame(Duration.millis(600),
                        new KeyValue(createAdRoot.opacityProperty(), 1),
                        new KeyValue(createAdRoot.translateYProperty(), 0)
                )
        );
        entranceTimeline.play();

        // ===== منطق اصلی =====
        loadCategories();
        loadCities();
        setupCategoryChangeListener();
    }

    private void loadCategories() {
        try {
            List<Category> categories = categoryService.getAllCategories();
            // فقط دسته‌های اصلی (parentCategory == null) نمایش داده شود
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

    @FXML
    private void onChooseImagesClicked() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg")
        );
        List<File> files = fileChooser.showOpenMultipleDialog(imagePreviewBox.getScene().getWindow());

        if (files == null || files.isEmpty()) return;

        for (File file : files) {
            selectedFiles.add(file);
        }
        refreshImagePreviews();
    }

    private Node createImagePreviewNode(File file) {

        ImageView thumb = new ImageView(
                new Image(
                        file.toURI().toString(),
                        145,
                        105,
                        false,
                        true,
                        true
                )
        );

        thumb.setFitWidth(145);
        thumb.setFitHeight(105);
        thumb.setPreserveRatio(false);

        thumb.getStyleClass().add("upload-preview-image");

        Button deleteBtn = new Button("×");
        deleteBtn.getStyleClass().add("image-remove-btn");

        deleteBtn.setOnAction(e -> {
            selectedFiles.remove(file);
            refreshImagePreviews();
        });

        StackPane previewCard = new StackPane();
        previewCard.getChildren().addAll(thumb, deleteBtn);

        previewCard.getStyleClass().add("upload-preview-card");

        StackPane.setAlignment(deleteBtn, Pos.TOP_RIGHT);
        StackPane.setMargin(deleteBtn, new Insets(6));

        return previewCard;
    }

    private void refreshImagePreviews() {
        imagePreviewBox.getChildren().clear();
        for (File file : selectedFiles) {
            imagePreviewBox.getChildren().add(createImagePreviewNode(file));
        }
    }

    private String uploadFileToServer(File file) throws IOException, InterruptedException {
        HttpClient client = HttpClient.newHttpClient();
        String boundary = "boundary-" + System.currentTimeMillis();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:8080/uploads/upload"))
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

        AdCreateRequest request = new AdCreateRequest();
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
            List<String> serverImagePaths = new ArrayList<>();
            for (File file : selectedFiles) {
                String fileName = uploadFileToServer(file);
                serverImagePaths.add("/uploads/images/" + fileName);
            }
            request.setImagePaths(serverImagePaths);

            advertisementService.createAd(request);
            AlertUtil.showInfo("Ad created successfully. Waiting for admin approval.");
            SceneSwitcher.switchTo("main.fxml");
        } catch (Exception e) {
            AlertUtil.showError("Error creating ad: " + e.getMessage());
        }
    }

    @FXML
    private void onCancelClicked() {
        SceneSwitcher.switchTo("main.fxml");
    }
}