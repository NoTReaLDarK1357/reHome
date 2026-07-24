package ir.aut.ce.ap.frontend.controller;

import ir.aut.ce.ap.frontend.service.AuthService;
import ir.aut.ce.ap.frontend.util.SceneSwitcher;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.net.URL;
import java.util.ResourceBundle;

public class RegisterController implements Initializable {

    @FXML
    private VBox registerCard;

    @FXML
    private TextField fullNameField;

    @FXML
    private TextField userNameField;

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private TextField phoneField;

    @FXML
    private Label errorLabel;

    @FXML
    private Label successLabel;

    @FXML
    private StackPane registerPhotoPanel;

    @FXML
    private ImageView registerPhotoView;

    private final AuthService authService = new AuthService();

    @Override
    public void initialize(URL location, ResourceBundle resources) {

        errorLabel.setVisible(false);
        successLabel.setVisible(false);

        /*
         * تصویر Register هم، دقیقاً مانند Login،
         * همراه پنل تصویر resize می‌شود.
         */
        registerPhotoView.fitWidthProperty().bind(
                registerPhotoPanel.widthProperty()
        );

        registerPhotoView.fitHeightProperty().bind(
                registerPhotoPanel.heightProperty()
        );

        registerCard.setOpacity(0);
        registerCard.setTranslateY(40);

        Timeline entranceTimeline = new Timeline(
                new KeyFrame(
                        Duration.ZERO,
                        new KeyValue(registerCard.opacityProperty(), 0),
                        new KeyValue(registerCard.translateYProperty(), 40)
                ),
                new KeyFrame(
                        Duration.millis(500),
                        new KeyValue(registerCard.opacityProperty(), 1),
                        new KeyValue(registerCard.translateYProperty(), 0)
                )
        );

        entranceTimeline.play();
    }

    @FXML
    public void handleRegister() {

        String fullName = fullNameField.getText().trim();
        String userName = userNameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText().trim();
        String phone = phoneField.getText().trim();

        if (fullName.isEmpty()
                || userName.isEmpty()
                || email.isEmpty()
                || password.isEmpty()
                || phone.isEmpty()) {

            showError("Please fill in all fields.");
            return;
        }

        if (!email.contains("@") || !email.contains(".")) {
            showError("Please enter a valid email address.");
            return;
        }

        if (password.length() < 8) {
            showError("Password must be at least 8 characters.");
            return;
        }

        AuthService.RegisterResult result = authService.registerWithMessage(
                fullName,
                userName,
                email,
                password,
                phone
        );

        if (result.success) {

            errorLabel.setVisible(false);

            successLabel.setText(
                    "Account created! You can now login."
            );

            successLabel.setVisible(true);

        } else {

            String errorMessage = result.errorMessage != null
                    ? result.errorMessage
                    : "Registration failed.";

            showError(errorMessage);
        }
    }

    @FXML
    public void goToLogin() {
        SceneSwitcher.getRootController().switchAuthPage("login.fxml");
    }

    private void showError(String message) {

        successLabel.setVisible(false);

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