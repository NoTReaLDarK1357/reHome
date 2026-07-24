package ir.aut.ce.ap.frontend.controller;

import ir.aut.ce.ap.frontend.exception.ApiException;
import ir.aut.ce.ap.frontend.model.Advertisement;
import ir.aut.ce.ap.frontend.model.Category;
import ir.aut.ce.ap.frontend.model.City;
import ir.aut.ce.ap.frontend.model.SearchRequest;
import ir.aut.ce.ap.frontend.service.AdvertisementService;
import ir.aut.ce.ap.frontend.service.CategoryService;
import ir.aut.ce.ap.frontend.service.CityService;
import ir.aut.ce.ap.frontend.util.NavigationContext;
import ir.aut.ce.ap.frontend.util.SceneSwitcher;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.util.Duration;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class SearchController implements Initializable {

    private static final double CARD_SIZE = 210;

    @FXML private BorderPane searchRoot;
    @FXML private ComboBox<City> cityComboBox;
    @FXML private ComboBox<Category> categoryComboBox;
    @FXML private ComboBox<Category> subcategoryComboBox;
    @FXML private TextField titleField;
    @FXML private TextField descriptionField;
    @FXML private TextField minPriceField;
    @FXML private TextField maxPriceField;
    @FXML private FlowPane resultsFlowPane;
    @FXML private Label resultsCountLabel;

    private final CityService cityService = new CityService();
    private final CategoryService categoryService = new CategoryService();
    private final AdvertisementService advertisementService = new AdvertisementService();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        searchRoot.setOpacity(0);
        searchRoot.setTranslateY(20);

        Timeline entrance = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(searchRoot.opacityProperty(), 0),
                        new KeyValue(searchRoot.translateYProperty(), 20)),
                new KeyFrame(Duration.millis(450),
                        new KeyValue(searchRoot.opacityProperty(), 1),
                        new KeyValue(searchRoot.translateYProperty(), 0))
        );
        entrance.play();

        loadCategories();
        loadCities();
        setupCategoryChangeListener();
        loadAllActiveAds();
    }

    private void loadCategories() {
        try {
            List<Category> categories = categoryService.getAllCategories();
            List<Category> parentCategories = categories.stream()
                    .filter(category -> category.getParentCategoryId() == null)
                    .toList();

            categoryComboBox.getItems().setAll(parentCategories);
            configureCategoryButtonCell(categoryComboBox, "All Categories");
        } catch (ApiException e) {
            showError(e.getMessage());
        }
    }

    private void loadCities() {
        try {
            cityComboBox.getItems().setAll(cityService.getAllCities());
            cityComboBox.setButtonCell(new ListCell<>() {
                @Override
                protected void updateItem(City item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText("All Cities");
                        setTextFill(Color.web("#E8C77D"));
                        setStyle("-fx-background-color: transparent;");
                    } else {
                        setText(item.getName());
                        setTextFill(Color.WHITE);
                    }
                }
            });
        } catch (ApiException e) {
            showError(e.getMessage());
        }
    }

    private void configureCategoryButtonCell(ComboBox<Category> comboBox, String emptyText) {
        comboBox.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Category item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(emptyText);
                    setTextFill(Color.web("#E8C77D"));
                    setStyle("-fx-background-color: transparent;");
                } else {
                    setText(item.getName());
                    setTextFill(Color.WHITE);
                }
            }
        });
    }

    private void setupCategoryChangeListener() {
        categoryComboBox.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, newValue) -> {
            subcategoryComboBox.getItems().clear();
            subcategoryComboBox.setValue(null);
            if (newValue != null) loadSubcategories(newValue.getId());
        });
    }

    private void loadSubcategories(Long parentId) {
        try {
            subcategoryComboBox.getItems().setAll(categoryService.getSubcategories(parentId));
            configureCategoryButtonCell(subcategoryComboBox, "All Subcategories");
        } catch (ApiException e) {
            showError("Error loading subcategories: " + e.getMessage());
        }
    }

    private void loadAllActiveAds() {
        try {
            renderResults(advertisementService.getAllActiveAds());
        } catch (ApiException e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void onApplyFiltersClicked() {
        try {
            SearchRequest request = new SearchRequest();
            String title = safeText(titleField);
            String description = safeText(descriptionField);
            String keyword = (title + " " + description).trim();

            request.setKeyword(keyword.isEmpty() ? null : keyword);
            request.setCityId(cityComboBox.getValue() != null ? cityComboBox.getValue().getId() : null);
            request.setCategoryId(categoryComboBox.getValue() != null ? categoryComboBox.getValue().getId() : null);
            request.setSubCategoryId(subcategoryComboBox.getValue() != null ? subcategoryComboBox.getValue().getId() : null);

            Double minPrice = parsePriceOrNull(minPriceField.getText());
            Double maxPrice = parsePriceOrNull(maxPriceField.getText());
            if (minPrice != null && maxPrice != null && minPrice > maxPrice) {
                showWarning("Min price cannot be greater than max price.");
                return;
            }

            request.setMinPrice(minPrice);
            request.setMaxPrice(maxPrice);
            renderResults(advertisementService.searchAds(request));
        } catch (NumberFormatException e) {
            showWarning("Min/Max price must be valid numbers.");
        } catch (ApiException e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void onClearFiltersClicked() {
        cityComboBox.setValue(null);
        categoryComboBox.setValue(null);
        subcategoryComboBox.getItems().clear();
        subcategoryComboBox.setValue(null);
        titleField.clear();
        descriptionField.clear();
        minPriceField.clear();
        maxPriceField.clear();
        loadAllActiveAds();
    }

    private void renderResults(List<Advertisement> advertisements) {
        resultsFlowPane.getChildren().clear();
        updateResultsCount(advertisements.size());

        for (Advertisement advertisement : advertisements) {
            resultsFlowPane.getChildren().add(buildSquareAdCard(advertisement));
        }
    }

    /* Visual-only replacement of the old ListView cells: no images are used. */
    private VBox buildSquareAdCard(Advertisement ad) {
        Label categoryIcon = new Label(categoryIconFor(ad.getCategoryName()));
        categoryIcon.getStyleClass().add("search-card-category-icon");

        Label categoryName = new Label(ad.getCategoryName() != null ? ad.getCategoryName() : "Other");
        categoryName.getStyleClass().add("search-card-category-name");

        VBox visualPanel = new VBox(8, categoryIcon, categoryName);
        visualPanel.setAlignment(Pos.CENTER);
        visualPanel.getStyleClass().add("search-card-visual");

        Label title = new Label(ad.getTitle() != null ? ad.getTitle() : "Untitled Ad");
        title.setWrapText(true);
        title.setMaxWidth(CARD_SIZE);
        title.getStyleClass().add("search-card-title");

        Label price = new Label(ad.getPrice() != null
                ? String.format("%,.0f Toman", ad.getPrice())
                : "Price on request");
        price.getStyleClass().add("search-card-price");

        String category = ad.getCategoryName() != null ? ad.getCategoryName() : "Other";
        String city = ad.getCityName() != null ? ad.getCityName() : "Unknown city";
        Label meta = new Label(category + "  |  " + city);
        meta.getStyleClass().add("search-card-meta");

        Label status = new Label(ad.getStatus() != null ? ad.getStatus() : "ACTIVE");
        status.getStyleClass().add("search-card-status");

        HBox bottomRow = new HBox(status);
        bottomRow.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(10, visualPanel, title, price, meta, bottomRow);
        card.setPrefWidth(CARD_SIZE + 28);
        card.setMaxWidth(CARD_SIZE + 28);
        card.getStyleClass().add("search-square-ad-card");
        card.setOnMouseClicked(event -> {
            NavigationContext.setSelectedAdId(ad.getId());
            SceneSwitcher.switchTo("ad_detail.fxml");
        });

        return card;
    }

    private String categoryIconFor(String category) {
        if (category == null) return "◇";
        String value = category.toLowerCase();
        if (value.contains("car") || value.contains("vehicle")) return "⌁";
        if (value.contains("home") || value.contains("furniture")) return "⌂";
        if (value.contains("electronic") || value.contains("mobile")) return "◫";
        if (value.contains("cloth") || value.contains("fashion")) return "♢";
        if (value.contains("book")) return "▤";
        return "◇";
    }

    private String safeText(TextField field) {
        return field.getText() == null ? "" : field.getText().trim();
    }

    private Double parsePriceOrNull(String text) {
        return text == null || text.isBlank() ? null : Double.parseDouble(text.trim());
    }

    private void updateResultsCount(int count) {
        resultsCountLabel.setText(count + (count == 1 ? " ad found" : " ads found"));
    }

    private void showError(String message) {
        new Alert(Alert.AlertType.ERROR, message).showAndWait();
    }

    private void showWarning(String message) {
        new Alert(Alert.AlertType.WARNING, message).showAndWait();
    }

    @FXML
    private void onBackClicked() {
        SceneSwitcher.switchTo("main.fxml");
    }
}
