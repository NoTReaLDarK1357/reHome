package ir.aut.ce.ap.frontend.util;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.net.URL;
import java.util.function.Consumer;

public class AlertUtil {

    private static final double WINDOW_WIDTH = 420;

    // =========== نمایش ارور (Error) ===========
    public static void showError(String message) {
        showCustomDialog("Error", message, Alert.AlertType.ERROR, ButtonType.OK);
    }

    // =========== نمایش هشدار (Warning) ===========
    public static void showWarning(String message) {
        showCustomDialog("Warning", message, Alert.AlertType.WARNING, ButtonType.OK);
    }

    // =========== نمایش اطلاعات (Information) ===========
    public static void showInfo(String message) {
        showCustomDialog("Information", message, Alert.AlertType.INFORMATION, ButtonType.OK);
    }

    // =========== نمایش تأییدیه (Confirmation) با دکمه‌های OK/Cancel ===========
    public static void showConfirmation(String message, Runnable onConfirm) {
        Stage stage = buildCustomStage("Confirmation", message, Alert.AlertType.CONFIRMATION, ButtonType.OK, ButtonType.CANCEL);
        stage.showAndWait();

        if (stage.getUserData() != null && stage.getUserData().equals(ButtonType.OK)) {
            onConfirm.run();
        }
    }

    // =========== نمایش دریافت ورودی متنی (Input Dialog) ===========
    public static void showInputDialog(String title, String header, String content, Consumer<String> onInput) {
        Stage stage = new Stage();
        stage.initStyle(StageStyle.TRANSPARENT);

        VBox root = new VBox();
        root.getStyleClass().add("rounded-dialog-root");
        root.setPadding(new Insets(0));

        // --- نوار عنوان سفارشی ---
        HBox headerBar = new HBox();
        headerBar.getStyleClass().add("custom-dialog-header");
        headerBar.setAlignment(Pos.CENTER_LEFT);
        headerBar.setPadding(new Insets(0, 16, 0, 16));

        Label headerLabel = new Label(title);
        headerLabel.getStyleClass().add("dialog-header-label");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button closeBtn = new Button("×");
        closeBtn.getStyleClass().add("dialog-close-btn");
        closeBtn.setOnAction(e -> stage.close());

        headerBar.getChildren().addAll(headerLabel, spacer, closeBtn);

        // --- محتوا ---
        VBox contentBox = new VBox();
        contentBox.setPadding(new Insets(20, 24, 24, 24));
        contentBox.setSpacing(16);
        contentBox.setAlignment(Pos.TOP_LEFT);

        Label headerText = new Label(header);
        headerText.getStyleClass().add("dialog-header-text");

        TextField inputField = new TextField();
        inputField.setPromptText(content);
        inputField.getStyleClass().add("input-field");

        Button submitBtn = new Button("Submit");
        submitBtn.getStyleClass().add("btn-primary");
        submitBtn.setPrefWidth(100);
        submitBtn.setAlignment(Pos.CENTER_RIGHT);

        HBox btnBox = new HBox(submitBtn);
        btnBox.setAlignment(Pos.CENTER_RIGHT);
        btnBox.setSpacing(12);

        contentBox.getChildren().addAll(headerText, inputField, btnBox);

        submitBtn.setOnAction(e -> {
            if (onInput != null) {
                onInput.accept(inputField.getText());
            }
            stage.close();
        });

        root.getChildren().addAll(headerBar, contentBox);

        Scene scene = new Scene(root, WINDOW_WIDTH, 250);
        scene.setFill(Color.TRANSPARENT);
        loadCssToScene(scene);

        stage.setScene(scene);
        stage.centerOnScreen();
        stage.showAndWait();
    }

    // =========== متد عمومی برای ساخت و نمایش دیالوگ‌های ساده (Error/Warning/Info) ===========
    private static void showCustomDialog(String title, String message, Alert.AlertType type, ButtonType... buttons) {
        Stage stage = buildCustomStage(title, message, type, buttons);
        stage.showAndWait();
    }

    // =========== متد اصلی سازنده Stage سفارشی با گوشه‌های گرد ===========
    private static Stage buildCustomStage(String title, String message, Alert.AlertType type, ButtonType... buttons) {
        Stage stage = new Stage();
        stage.initStyle(StageStyle.TRANSPARENT);

        VBox root = new VBox();
        root.getStyleClass().add("rounded-dialog-root");

        // --- نوار عنوان سفارشی ---
        HBox headerBar = new HBox();
        headerBar.getStyleClass().add("custom-dialog-header");
        headerBar.setAlignment(Pos.CENTER_LEFT);
        headerBar.setPadding(new Insets(0, 16, 0, 16));

        Label headerLabel = new Label(title);
        headerLabel.getStyleClass().add("dialog-header-label");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button closeBtn = new Button("×");
        closeBtn.getStyleClass().add("dialog-close-btn");
        closeBtn.setOnAction(e -> stage.close());

        headerBar.getChildren().addAll(headerLabel, spacer, closeBtn);

        // --- محتوا و متن (بدون ایموجی و آیکون) ---
        VBox contentBox = new VBox();
        contentBox.setPadding(new Insets(20, 24, 24, 24));
        contentBox.setSpacing(8);
        contentBox.setAlignment(Pos.CENTER_LEFT);

        // عنوان خطا یا هشدار (مثلاً: "Error" یا "Warning") که رنگ بنفش دارد
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("dialog-content-title");

        // متن اصلی پیام
        Label messageLabel = new Label(message);
        messageLabel.getStyleClass().add("dialog-content-text");
        messageLabel.setWrapText(true);

        // --- نوار دکمه‌ها ---
        HBox buttonBar = new HBox();
        buttonBar.setAlignment(Pos.CENTER_RIGHT);
        buttonBar.setSpacing(12);
        buttonBar.setPadding(new Insets(12, 0, 0, 0));

        for (ButtonType btnType : buttons) {
            Button btn = new Button(btnType.getText());
            btn.getStyleClass().add(btnType == ButtonType.OK ? "btn-primary" : "btn-secondary");
            btn.setPrefWidth(80);
            btn.setOnAction(e -> {
                stage.setUserData(btnType);
                stage.close();
            });
            buttonBar.getChildren().add(btn);
        }

        contentBox.getChildren().addAll(titleLabel, messageLabel, new Region(), buttonBar);

        root.getChildren().addAll(headerBar, contentBox);

        Scene scene = new Scene(root, WINDOW_WIDTH, -1); // ارتفاع خودکار
        scene.setFill(Color.TRANSPARENT);

        loadCssToScene(scene);
        stage.setScene(scene);
        stage.centerOnScreen();

        return stage;
    }

    // =========== متد لود کردن فایل CSS ===========
    private static void loadCssToScene(Scene scene) {
        try {
            URL cssUrl = AlertUtil.class.getResource("/ir/aut/ce/ap/frontend/view/styles.css");
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            } else {
                System.err.println("Warning: Could not find styles.css for Dialogs.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}