package ir.aut.ce.ap.frontend;

import ir.aut.ce.ap.frontend.util.SceneSwitcher;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.net.URL;

public class MainApplication extends Application {

    @Override
    public void start(Stage stage) {
        SceneSwitcher.setPrimaryStage(stage);
        stage.setTitle("Classified Ad");
        stage.setWidth(1366);
        stage.setHeight(820);
        stage.setMinWidth(1100);
        stage.setMinHeight(700);
        stage.centerOnScreen();

        try {
            // 1. بارگذاری قالب اصلی (شامل منوی کناری)
            URL url = getClass().getResource("/ir/aut/ce/ap/frontend/view/RootLayout.fxml");
            FXMLLoader loader = new FXMLLoader(url);
            Scene scene = new Scene(loader.load());
            scene.setFill(Color.web("#0F172A"));
            stage.setScene(scene);
            stage.show();

            // 2. بلافاصله صفحه لاگین را در وسط قالب اصلی بارگذاری کن
            SceneSwitcher.switchTo("login.fxml");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch();
    }
}