package ir.aut.ce.ap.frontend.controller;

import ir.aut.ce.ap.frontend.exception.ApiException;
import ir.aut.ce.ap.frontend.model.Conversation;
import ir.aut.ce.ap.frontend.service.ConversationService;
import ir.aut.ce.ap.frontend.util.NavigationContext;
import ir.aut.ce.ap.frontend.util.SceneSwitcher;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.Duration;

import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;

public class ConversationsController implements Initializable {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @FXML private BorderPane conversationsRoot;  // برای انیمیشن
    @FXML private ListView<Conversation> conversationsListView;

    private final ConversationService conversationService = new ConversationService();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // ===== انیمیشن ورود صفحه (Fade-in + Slide-up) =====
        conversationsRoot.setOpacity(0);
        conversationsRoot.setTranslateY(30);

        Timeline entranceTimeline = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(conversationsRoot.opacityProperty(), 0),
                        new KeyValue(conversationsRoot.translateYProperty(), 30)
                ),
                new KeyFrame(Duration.millis(600),
                        new KeyValue(conversationsRoot.opacityProperty(), 1),
                        new KeyValue(conversationsRoot.translateYProperty(), 0)
                )
        );
        entranceTimeline.play();

        // ===== منطق اصلی =====
        setupCellFactory();
        loadConversations();

        // هندلر تک کلیک برای کل لیست (ورود به چت)
        conversationsListView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 1) {
                Conversation selectedConversation = conversationsListView.getSelectionModel().getSelectedItem();
                if (selectedConversation != null) {
                    NavigationContext.setSelectedConversationId(selectedConversation.getId());
                    SceneSwitcher.switchTo("chat.fxml");
                }
            }
        });
    }

    private void loadConversations() {
        try {
            List<Conversation> conversations = conversationService.getUserConversations();
            conversationsListView.getItems().setAll(conversations);
        } catch (ApiException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
        }
    }

    private void setupCellFactory() {
        conversationsListView.setCellFactory(list -> new ListCell<>() {

            private final Label title = new Label();
            private final Label preview = new Label();
            private final Label timeLabel = new Label();
            private final Button deleteButton = new Button("Delete"); // متن دکمه تغییر کرد
            private final HBox cardContainer = new HBox();
            private final VBox infoBox = new VBox(4);

            {
                title.getStyleClass().add("ad-title");
                preview.getStyleClass().add("ad-meta");
                timeLabel.getStyleClass().add("conversation-time-label");

                // *** تغییر کلاس دکمه به استایل استاندارد پروژه (قرمز) ***
                deleteButton.getStyleClass().add("btn-danger");

                cardContainer.getStyleClass().add("ad-card");
                cardContainer.setAlignment(Pos.CENTER_LEFT);
                cardContainer.setSpacing(12); // فاصله مناسب بین متن و دکمه

                HBox.setHgrow(infoBox, Priority.ALWAYS);
                infoBox.getChildren().addAll(title, preview, timeLabel);
                cardContainer.getChildren().addAll(infoBox, deleteButton);
            }

            @Override
            protected void updateItem(Conversation conversation, boolean empty) {
                super.updateItem(conversation, empty);
                if (empty || conversation == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }

                title.setText(conversation.getOtherUserName() + " - " + conversation.getAdvertisementTitle());
                preview.setText(conversation.getLastMessage() != null
                        ? conversation.getLastMessage()
                        : "No messages yet");
                timeLabel.setText(conversation.getLastMessageTime() != null
                        ? conversation.getLastMessageTime().format(TIME_FORMAT)
                        : "");

                // جلوگیری از کلیک تصادفی روی کارت هنگام کلیک روی دکمه حذف
                deleteButton.setOnAction(e -> {
                    e.consume(); // کلیک دکمه به لیست اصلی ارسال نمی‌شود
                    handleDelete(conversation);
                });

                setGraphic(cardContainer);
                setText(null);
            }
        });
    }

    // متد مدیریت حذف چت
    private void handleDelete(Conversation conversation) {
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION,
                "Are you sure you want to delete this conversation?", ButtonType.YES, ButtonType.NO);
        confirmAlert.setTitle("Confirm Deletion");
        confirmAlert.setHeaderText(null);

        confirmAlert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                try {
                    conversationService.deleteConversation(conversation.getId());
                    // بارگذاری مجدد لیست برای حذف آیتم از صفحه
                    loadConversations();
                } catch (ApiException e) {
                    new Alert(Alert.AlertType.ERROR, "Error deleting conversation: " + e.getMessage()).showAndWait();
                }
            }
        });
    }

    @FXML
    private void onBackClicked() {
        SceneSwitcher.switchTo("main.fxml");
    }
}