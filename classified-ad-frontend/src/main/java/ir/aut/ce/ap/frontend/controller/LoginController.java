package ir.aut.ce.ap.frontend.controller;

import ir.aut.ce.ap.frontend.service.AuthService;
import ir.aut.ce.ap.frontend.util.SceneSwitcher;
import ir.aut.ce.ap.frontend.util.SessionManager;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.net.URL;
import java.util.ResourceBundle;

public class LoginController implements Initializable {

    @FXML
    private VBox loginCard;

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

    @FXML
    private ImageView loginPhotoView;

    @FXML
    private ImageView logoImageView;

    @FXML
    private StackPane loginPhotoPanel;

    private final AuthService authService = new AuthService();

    @Override
    public void initialize(URL location, ResourceBundle resources) {

        errorLabel.setVisible(false);

        loadImageSafely(
                "/ir/aut/ce/ap/frontend/view/login-photo.jpg",
                loginPhotoView
        );

        loadImageSafely(
                "/ir/aut/ce/ap/frontend/view/logo.png",
                logoImageView
        );

        /*
         * تصویر همیشه دقیقاً هم‌اندازه‌ی پنل عکس می‌ماند.
         * این بخش فقط مربوط به ظاهر است و هیچ منطق Login را تغییر نمی‌دهد.
         */
        loginPhotoView.fitWidthProperty().bind(loginPhotoPanel.widthProperty());
        loginPhotoView.fitHeightProperty().bind(loginPhotoPanel.heightProperty());

        loginCard.setOpacity(0);
        loginCard.setTranslateY(40);

        Timeline entranceTimeline = new Timeline(
                new KeyFrame(
                        Duration.ZERO,
                        new KeyValue(loginCard.opacityProperty(), 0),
                        new KeyValue(loginCard.translateYProperty(), 40)
                ),
                new KeyFrame(
                        Duration.millis(500),
                        new KeyValue(loginCard.opacityProperty(), 1),
                        new KeyValue(loginCard.translateYProperty(), 0)
                )
        );

        entranceTimeline.play();
    }

    private void loadImageSafely(String classpathLocation, ImageView target) {
        try {
            var stream = getClass().getResourceAsStream(classpathLocation);

            if (stream != null) {
                target.setImage(new Image(stream));
            }
        } catch (Exception ignored) {
        }
    }

    @FXML
    public void handleLogin() {

        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            showError("Please fill in all fields.");
            return;
        }

        AuthService.LoginResult result = authService.login(username, password);

        if (result.success) {

            errorLabel.setVisible(false);

            SceneSwitcher.getRootController().updateWelcomeMessage();
            SceneSwitcher.getRootController().showMainApp();

            if (SessionManager.getInstance().isAdmin()) {
                SceneSwitcher.switchTo("admin_panel.fxml");
            }

        } else {
            // *** تغییر مهم: نمایش پیام واقعی ارسال‌شده از سرور ***
            String errorMessage = result.message != null ? result.message : "Invalid username or password.";
            showError(errorMessage);
        }
    }

    @FXML
    public void goToRegister() {
        SceneSwitcher.getRootController().switchAuthPage("register.fxml");
    }

    private void showError(String message) {

        errorLabel.setText(message);
        errorLabel.setVisible(true);

        Timeline shakeTimeline = new Timeline(
                new KeyFrame(
                        Duration.ZERO,
                        new KeyValue(errorLabel.translateXProperty(), 0)
                ),
                new KeyFrame(
                        Duration.millis(50),
                        new KeyValue(errorLabel.translateXProperty(), 15)
                ),
                new KeyFrame(
                        Duration.millis(100),
                        new KeyValue(errorLabel.translateXProperty(), -15)
                ),
                new KeyFrame(
                        Duration.millis(150),
                        new KeyValue(errorLabel.translateXProperty(), 10)
                ),
                new KeyFrame(
                        Duration.millis(200),
                        new KeyValue(errorLabel.translateXProperty(), -10)
                ),
                new KeyFrame(
                        Duration.millis(250),
                        new KeyValue(errorLabel.translateXProperty(), 5)
                ),
                new KeyFrame(
                        Duration.millis(300),
                        new KeyValue(errorLabel.translateXProperty(), -5)
                ),
                new KeyFrame(
                        Duration.millis(350),
                        new KeyValue(errorLabel.translateXProperty(), 0)
                )
        );

        shakeTimeline.play();
    }
}