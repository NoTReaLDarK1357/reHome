package ir.aut.ce.ap.frontend.controller;

import ir.aut.ce.ap.frontend.util.SceneSwitcher;
import ir.aut.ce.ap.frontend.util.SessionManager;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;

import java.net.URL;
import java.util.ResourceBundle;

public class RootLayoutController implements Initializable {

    @FXML private BorderPane mainAppLayer;
    @FXML private StackPane contentPane;

    @FXML private StackPane authOverlayLayer;
    @FXML private StackPane authContentPane;

    @FXML private Label welcomeLabel;
    @FXML private Button adminPanelButton;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        SceneSwitcher.setRootController(this);
        updateWelcomeMessage();
        switchAuthPage("login.fxml");
    }

    // ==================== مدیریت لایه‌ها ====================

    public void switchAuthPage(String fxmlFile) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ir/aut/ce/ap/frontend/view/" + fxmlFile));
            Node page = loader.load();
            authContentPane.getChildren().clear();
            authContentPane.getChildren().add(page);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void switchPage(String fxmlFile) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ir/aut/ce/ap/frontend/view/" + fxmlFile));
            Node page = loader.load();
            contentPane.getChildren().clear();
            contentPane.getChildren().add(page);
        } catch (Exception e) {
            System.err.println("Failed to load page: " + fxmlFile);
            e.printStackTrace();
        }
    }

    public void showMainApp() {
        authOverlayLayer.setVisible(false);
        authOverlayLayer.setManaged(false);

        mainAppLayer.setVisible(true);
        mainAppLayer.setManaged(true);

        loadHomePage();
    }

    public void loadHomePage() {
        switchPage("main.fxml");
    }

    public void showAuthOverlay() {
        mainAppLayer.setVisible(false);
        mainAppLayer.setManaged(false);

        authOverlayLayer.setVisible(true);
        authOverlayLayer.setManaged(true);
        switchAuthPage("login.fxml");
    }

    // ==================== به‌روزرسانی هدر ====================

    public void updateWelcomeMessage() {
        String username = SessionManager.getInstance().getUsername();
        if (username != null && !username.isEmpty()) {
            welcomeLabel.setText("Welcome, " + username);
        } else {
            welcomeLabel.setText("Welcome");
        }

        boolean isAdmin = SessionManager.getInstance().isAdmin();
        adminPanelButton.setVisible(isAdmin);
        adminPanelButton.setManaged(isAdmin);
    }

    // ==================== دکمه‌های منو ====================

    // *** استفاده از Platform.runLater برای اطمینان از اجرا در رشته JavaFX ***
    @FXML private void onHomeClicked() {
        Platform.runLater(this::loadHomePage);
    }

    @FXML private void onSearchNavClicked() { Platform.runLater(() -> switchPage("search.fxml")); }
    @FXML private void onCreateAdClicked() { Platform.runLater(() -> switchPage("create_ad.fxml")); }
    @FXML private void onFavoritesClicked() { Platform.runLater(() -> switchPage("favorites.fxml")); }
    @FXML private void onMessagesClicked() { Platform.runLater(() -> switchPage("conversations.fxml")); }
    @FXML private void onMyAdsClicked() { Platform.runLater(() -> switchPage("my_ads.fxml")); }
    @FXML private void onMyRatingsClicked() { Platform.runLater(() -> switchPage("my_ratings.fxml")); }
    @FXML private void onAdminPanelClicked() { Platform.runLater(() -> switchPage("admin_panel.fxml")); }

    @FXML private void onLogoutClicked() {
        SessionManager.getInstance().clearSession();
        updateWelcomeMessage();
        Platform.runLater(this::showAuthOverlay);
    }
}