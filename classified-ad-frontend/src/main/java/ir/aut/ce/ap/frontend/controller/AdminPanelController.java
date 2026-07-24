package ir.aut.ce.ap.frontend.controller;

import ir.aut.ce.ap.frontend.exception.ApiException;
import ir.aut.ce.ap.frontend.model.AdminDashboardStats;
import ir.aut.ce.ap.frontend.model.Advertisement;
import ir.aut.ce.ap.frontend.model.User;
import ir.aut.ce.ap.frontend.service.AdminService;
import ir.aut.ce.ap.frontend.service.AdvertisementService;
import ir.aut.ce.ap.frontend.util.AlertUtil;
import ir.aut.ce.ap.frontend.util.SceneSwitcher;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.Duration;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class AdminPanelController implements Initializable {

    @FXML private BorderPane adminRoot;
    @FXML private ListView<Advertisement> pendingAdsListView;
    @FXML private ListView<User> usersListView;
    @FXML private ListView<Advertisement> allAdsListView;
    @FXML private TabPane adminTabPane;
    @FXML private Tab dashboardTab;
    @FXML private GridPane statsGrid;

    private final AdminService adminService = new AdminService();
    private final AdvertisementService advertisementService = new AdvertisementService();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // انیمیشن ورود صفحه
        adminRoot.setOpacity(0);
        adminRoot.setTranslateY(30);
        Timeline entranceTimeline = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(adminRoot.opacityProperty(), 0),
                        new KeyValue(adminRoot.translateYProperty(), 30)
                ),
                new KeyFrame(Duration.millis(600),
                        new KeyValue(adminRoot.opacityProperty(), 1),
                        new KeyValue(adminRoot.translateYProperty(), 0)
                )
        );
        entranceTimeline.play();

        setupPendingAdsCellFactory();
        setupUsersCellFactory();
        setupAllAdsCellFactory();

        loadPendingAds();
        loadUsers();
        loadAllAds();

        // ===== بخش داشبورد =====
        adminTabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
            if (newTab == dashboardTab) {
                loadDashboardStats();
            }
        });

        if (adminTabPane.getSelectionModel().getSelectedItem() == dashboardTab) {
            loadDashboardStats();
        }
    }

    private void loadDashboardStats() {
        try {
            AdminDashboardStats stats = adminService.getDashboardStats();
            displayStats(stats);
        } catch (ApiException e) {
            AlertUtil.showError("Could not load statistics: " + e.getMessage());
        }
    }

    private void displayStats(AdminDashboardStats stats) {
        statsGrid.getChildren().clear();

        statsGrid.add(createStatCard("Total Users", String.valueOf(stats.getTotalUsers()), "#3B82F6", "👤"), 0, 0);
        statsGrid.add(createStatCard("Total Ads", String.valueOf(stats.getTotalAds()), "#10B981", "📦"), 1, 0);
        statsGrid.add(createStatCard("Pending Ads", String.valueOf(stats.getPendingAds()), "#F59E0B", "⏳"), 0, 1);
        statsGrid.add(createStatCard("Admin Reviews", String.valueOf(stats.getTotalAdminReviews()), "#8B5CF6", "📋"), 1, 1);

        Timeline fadeIn = new Timeline();
        for (int i = 0; i < statsGrid.getChildren().size(); i++) {
            Node card = statsGrid.getChildren().get(i);
            card.setOpacity(0);
            card.setTranslateY(20);
            KeyFrame kf = new KeyFrame(Duration.millis(100 + i * 100),
                    new KeyValue(card.opacityProperty(), 1),
                    new KeyValue(card.translateYProperty(), 0)
            );
            fadeIn.getKeyFrames().add(kf);
        }
        fadeIn.play();
    }

    private VBox createStatCard(String label, String value, String colorHex, String icon) {
        Label iconLabel = new Label(icon);
        iconLabel.getStyleClass().add("stats-icon");
        iconLabel.setStyle("-fx-text-fill: " + colorHex + ";");

        Label valueLabel = new Label(value);
        valueLabel.getStyleClass().add("stats-value");

        Label labelLabel = new Label(label);
        labelLabel.getStyleClass().add("stats-label");

        VBox card = new VBox(6, iconLabel, valueLabel, labelLabel);
        card.setAlignment(Pos.CENTER);
        card.getStyleClass().add("stats-card");

        return card;
    }

    // ==================== Existing Code (Pending, Users, All Ads) ====================
    private void loadPendingAds() {
        try {
            List<Advertisement> ads = adminService.getPendingAds();
            pendingAdsListView.getItems().setAll(ads);
        } catch (ApiException e) {
            AlertUtil.showError(e.getMessage());
        }
    }

    private void setupPendingAdsCellFactory() {
        pendingAdsListView.setCellFactory(list -> new ListCell<>() {
            private final Label title = new Label();
            private final Label meta = new Label();
            private final Button approveButton = new Button("Approve");
            private final Button rejectButton = new Button("Reject");
            {
                title.getStyleClass().add("ad-title");
                meta.getStyleClass().add("ad-meta");
                approveButton.getStyleClass().add("btn-success");
                rejectButton.getStyleClass().add("btn-danger");
            }
            @Override
            protected void updateItem(Advertisement ad, boolean empty) {
                super.updateItem(ad, empty);
                if (empty || ad == null) {
                    setGraphic(null);
                    return;
                }
                title.setText(ad.getTitle());
                meta.setText(ad.getCategoryName() + "  |  " + ad.getCityName() + "  •  " + String.format("%,.0f Toman", ad.getPrice()));
                approveButton.setOnAction(e -> onApproveClicked(ad));
                rejectButton.setOnAction(e -> onRejectClicked(ad));
                VBox textBox = new VBox(4, title, meta);
                HBox card = new HBox(16, textBox, spacer(), approveButton, rejectButton);
                card.getStyleClass().add("ad-card");
                card.setAlignment(Pos.CENTER_LEFT);
                setGraphic(card);
            }
            private Region spacer() { Region r = new Region(); HBox.setHgrow(r, Priority.ALWAYS); return r; }
        });
    }

    private void onApproveClicked(Advertisement ad) {
        try {
            adminService.approveAd(ad.getId());
            pendingAdsListView.getItems().remove(ad);
        } catch (ApiException e) {
            AlertUtil.showError("Error approving ad: " + e.getMessage());
        } finally {
            loadDashboardStats();
        }
    }

    private void onRejectClicked(Advertisement ad) {
        AlertUtil.showInputDialog(
                "Reject Ad",
                "Reject \"" + ad.getTitle() + "\"",
                "Rejection reason:",
                (reason) -> {
                    if (reason.isBlank()) {
                        AlertUtil.showWarning("Rejection reason is required.");
                        return;
                    }
                    try {
                        adminService.rejectAd(ad.getId(), reason);
                        pendingAdsListView.getItems().remove(ad);
                    } catch (ApiException e) {
                        AlertUtil.showError("Error rejecting ad: " + e.getMessage());
                    } finally {
                        loadDashboardStats();
                    }
                }
        );
    }

    private void loadUsers() {
        try {
            List<User> users = adminService.getAllUsers();
            usersListView.getItems().setAll(users);
        } catch (ApiException e) {
            AlertUtil.showError(e.getMessage());
        }
    }

    private void setupUsersCellFactory() {
        usersListView.setCellFactory(list -> new ListCell<>() {
            private final Label name = new Label();
            private final Label meta = new Label();
            private final Button blockButton = new Button("Block");
            private final Button unblockButton = new Button("Unblock");
            private final Button deleteButton = new Button("Delete");
            {
                name.getStyleClass().add("ad-title");
                meta.getStyleClass().add("ad-meta");
                blockButton.getStyleClass().add("btn-neutral");
                unblockButton.getStyleClass().add("btn-success");
                deleteButton.getStyleClass().add("btn-danger");
            }
            @Override
            protected void updateItem(User user, boolean empty) {
                super.updateItem(user, empty);
                if (empty || user == null) {
                    setGraphic(null);
                    return;
                }
                name.setText(user.getFullName() + " (" + user.getUserName() + ")");
                meta.setText(user.getRole() + "  |  " + user.getStatus());
                blockButton.setOnAction(e -> onBlockClicked(user));
                unblockButton.setOnAction(e -> onUnblockClicked(user));
                deleteButton.setOnAction(e -> onDeleteClicked(user));
                VBox textBox = new VBox(4, name, meta);
                HBox card = new HBox(12, textBox, spacer(), blockButton, unblockButton, deleteButton);
                card.getStyleClass().add("ad-card");
                card.setAlignment(Pos.CENTER_LEFT);
                setGraphic(card);
            }
            private Region spacer() { Region r = new Region(); HBox.setHgrow(r, Priority.ALWAYS); return r; }
        });
    }

    private void onBlockClicked(User user) {
        try {
            adminService.blockUser(user.getId());
            loadUsers();
        } catch (ApiException e) {
            AlertUtil.showError(e.getMessage());
        }
    }

    private void onUnblockClicked(User user) {
        try {
            adminService.unblockUser(user.getId());
            loadUsers();
        } catch (ApiException e) {
            AlertUtil.showError(e.getMessage());
        }
    }

    private void onDeleteClicked(User user) {
        AlertUtil.showConfirmation(
                "Delete user " + user.getUserName() + "? This cannot be undone.",
                () -> {
                    try {
                        adminService.deleteUser(user.getId());
                        usersListView.getItems().remove(user);
                    } catch (ApiException e) {
                        AlertUtil.showError(e.getMessage());
                    }
                }
        );
    }

    private void loadAllAds() {
        try {
            List<Advertisement> ads = advertisementService.getAllAdsForAdmin();
            allAdsListView.getItems().setAll(ads);
        } catch (ApiException e) {
            AlertUtil.showError(e.getMessage());
        }
    }

    private void setupAllAdsCellFactory() {
        allAdsListView.setCellFactory(list -> new ListCell<>() {
            private final Label title = new Label();
            private final Label meta = new Label();
            private final Button deleteButton = new Button("Delete");

            {
                title.getStyleClass().add("ad-title");
                meta.getStyleClass().add("ad-meta");
                deleteButton.getStyleClass().add("btn-danger");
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

                deleteButton.setOnAction(e -> onDeleteAllAdsClicked(ad));

                VBox textBox = new VBox(4, title, meta);
                HBox card = new HBox(12, textBox, spacer(), deleteButton);
                card.getStyleClass().add("ad-card");
                card.setAlignment(Pos.CENTER_LEFT);

                setGraphic(card);
            }

            private Region spacer() {
                Region r = new Region();
                HBox.setHgrow(r, Priority.ALWAYS);
                return r;
            }
        });
    }

    private void onDeleteAllAdsClicked(Advertisement ad) {
        AlertUtil.showConfirmation(
                "Delete ad \"" + ad.getTitle() + "\" as Admin? This cannot be undone.",
                () -> {
                    try {
                        advertisementService.deleteAd(ad.getId());
                        allAdsListView.getItems().remove(ad);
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