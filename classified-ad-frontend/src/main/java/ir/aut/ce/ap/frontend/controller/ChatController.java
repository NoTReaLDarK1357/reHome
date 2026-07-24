package ir.aut.ce.ap.frontend.controller;

import ir.aut.ce.ap.frontend.exception.ApiException;
import ir.aut.ce.ap.frontend.model.Message;
import ir.aut.ce.ap.frontend.service.MessageService;
import ir.aut.ce.ap.frontend.util.AlertUtil;
import ir.aut.ce.ap.frontend.util.NavigationContext;
import ir.aut.ce.ap.frontend.util.SceneSwitcher;
import ir.aut.ce.ap.frontend.util.SessionManager;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;

public class ChatController implements Initializable {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    @FXML private BorderPane chatRoot;
    @FXML private VBox messagesBox;
    @FXML private TextField messageField;

    private final MessageService messageService = new MessageService();

    private Long conversationId;
    private Timeline pollingTimeline;

    // متغیرهای کش برای جلوگیری از رندر مجدد بی‌مورد
    private int lastMessageCount = 0;
    private long lastUnreadCount = 0;
    private int lastMyReadHash = 0; // **هش وضعیت دیده شدن پیام‌های خود کاربر**

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        chatRoot.setOpacity(0);
        chatRoot.setTranslateY(30);

        Timeline entranceTimeline = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(chatRoot.opacityProperty(), 0),
                        new KeyValue(chatRoot.translateYProperty(), 30)
                ),
                new KeyFrame(Duration.millis(600),
                        new KeyValue(chatRoot.opacityProperty(), 1),
                        new KeyValue(chatRoot.translateYProperty(), 0)
                )
        );
        entranceTimeline.play();

        conversationId = NavigationContext.getSelectedConversationId();
        if (conversationId == null) {
            AlertUtil.showError("No conversation selected.");
            return;
        }

        loadMessages();

        pollingTimeline = new Timeline(new KeyFrame(Duration.seconds(4), e -> loadMessages()));
        pollingTimeline.setCycleCount(Timeline.INDEFINITE);
        pollingTimeline.play();
    }

    private void loadMessages() {
        try {
            List<Message> messages = messageService.getMessages(conversationId);
            Long currentUserId = SessionManager.getInstance().getUserId();

            // محاسبه تعداد پیام‌های خوانده‌نشده برای کاربر جاری (پیام‌های دیگران)
            long currentUnreadCount = messages.stream()
                    .filter(msg -> !msg.getSenderId().equals(currentUserId) && !msg.isRead())
                    .count();

            // **محاسبه هش وضعیت پیام‌های ارسال شده توسط خود کاربر**
            int currentMyReadHash = messages.stream()
                    .filter(msg -> msg.getSenderId().equals(currentUserId))
                    .mapToInt(msg -> msg.isRead() ? 1 : 0)
                    .sum();

            // اگر تعداد، تعداد خوانده‌نشده‌ها و هش پیام‌های خودم تغییر نکرده باشد، رندر نکن
            if (messages.size() == lastMessageCount &&
                    currentUnreadCount == lastUnreadCount &&
                    currentMyReadHash == lastMyReadHash) {
                return;
            }

            // به‌روزرسانی مقادیر کش شده
            lastMessageCount = messages.size();
            lastUnreadCount = currentUnreadCount;
            lastMyReadHash = currentMyReadHash;

            messagesBox.getChildren().clear();

            for (Message message : messages) {
                messagesBox.getChildren().add(buildMessageBubble(message, currentUserId));
            }
        } catch (ApiException e) {
            System.out.println("Failed to load messages: " + e.getMessage());
        }
    }

    private HBox buildMessageBubble(Message message, Long currentUserId) {
        boolean isMine = message.getSenderId().equals(currentUserId);

        Label senderLabel = new Label(isMine ? "You" : message.getSenderName());
        senderLabel.getStyleClass().add("message-sender-label");

        Label bubble = new Label(message.getContent());
        bubble.setWrapText(true);
        bubble.setMaxWidth(320);
        bubble.getStyleClass().add(isMine ? "bubble-mine" : "bubble-other");

        Label timeLabel = new Label(message.getSentAt() != null ? message.getSentAt().format(TIME_FORMAT) : "");
        timeLabel.getStyleClass().add("message-time-label");

        // برچسب وضعیت پیام به انگلیسی
        Label seenLabel = new Label();
        if (isMine && message.isRead()) {
            seenLabel.setText("Seen ✓"); // دیده شد
            seenLabel.getStyleClass().add("message-seen-label");
            seenLabel.setStyle("-fx-text-fill: #4ADE80; -fx-font-size: 10px;");
        } else if (isMine && !message.isRead()) {
            seenLabel.setText("Sent"); // ارسال شد (هنوز دیده نشده)
            seenLabel.getStyleClass().add("message-seen-label");
            seenLabel.setStyle("-fx-text-fill: rgba(255,255,255,0.4); -fx-font-size: 10px;");
        }

        VBox column = new VBox(2, senderLabel, bubble, timeLabel);
        HBox mainRow = new HBox(column);
        mainRow.setSpacing(8);
        mainRow.setAlignment(isMine ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);

        if (isMine) {
            VBox rightContent = new VBox(2, mainRow, seenLabel);
            rightContent.setAlignment(Pos.CENTER_RIGHT);
            HBox finalRow = new HBox(rightContent);
            finalRow.setAlignment(Pos.CENTER_RIGHT);
            return finalRow;
        } else {
            return mainRow;
        }
    }

    @FXML
    private void onSendClicked() {
        String content = messageField.getText().trim();
        if (content.isEmpty()) {
            return;
        }

        try {
            messageService.sendMessage(conversationId, content);
            messageField.clear();
            loadMessages();
        } catch (ApiException e) {
            AlertUtil.showError(e.getMessage());
        }
    }

    @FXML
    private void onBackClicked() {
        if (pollingTimeline != null) {
            pollingTimeline.stop();
        }
        SceneSwitcher.switchTo("conversations.fxml");
    }
}