package ir.aut.ce.ap.frontend.util;

import ir.aut.ce.ap.frontend.controller.RootLayoutController;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.net.URL;

public class SceneSwitcher {

    private static Stage primaryStage;
    private static RootLayoutController rootController;

    public static void setPrimaryStage(Stage stage) {
        primaryStage = stage;
    }

    // دریافت کنترلر اصلی بعد از لود شدن آن
    public static void setRootController(RootLayoutController controller) {
        rootController = controller;
    }

    // *** متد جدید: دریافت کنترلر اصلی برای استفاده در سایر کنترلرها ***
    public static RootLayoutController getRootController() {
        return rootController;
    }

    // متد اصلی تغییر صفحات (در تمام حالات فقط وسط صفحه را عوض می‌کند)
    public static void switchTo(String fxmlFile) {
        if (rootController != null) {
            // تغییر محتوای وسط (برای تمام صفحات، حتی لاگین و رجیستر)
            rootController.switchPage(fxmlFile);
        } else {
            System.err.println("Error: RootLayoutController not initialized!");
            Platform.runLater(() -> {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Loading Error");
                alert.setHeaderText("System Error");
                alert.setContentText("Root controller is missing. Please restart the application.");
                alert.showAndWait();
            });
        }
    }
}