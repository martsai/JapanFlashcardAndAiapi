package GuiFx;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import org.json.JSONObject;
import service.AiConversationService;

public class ConversationScreen {

    private final Scene scene;
    private final VBox chatHistoryBox;
    private final TextField userInputField;
    private final Button sendButton;
    private final ScrollPane scrollPane;
    private final AiConversationService aiService;

    public ConversationScreen(Runnable onBackClicked) {
        this.aiService = new AiConversationService();
        VBox rootLayout = new VBox();
        rootLayout.getStyleClass().add("root");

        // --- Header ---
        Button backButton = createBackButton(onBackClicked);
        Label titleLabel = new Label("สนทนากับ AI");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #1F2937;");
        HBox header = new HBox(20, backButton, titleLabel);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(15, 20, 15, 20));
        header.setStyle("-fx-background-color: white; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 10, 0, 0, 5);");

        // --- Chat History Area ---
        this.chatHistoryBox = new VBox(10);
        chatHistoryBox.setPadding(new Insets(20));
        this.scrollPane = new ScrollPane(chatHistoryBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        // --- Input Area ---
        this.userInputField = new TextField();
        userInputField.setPromptText("พิมพ์ข้อความเป็นภาษาญี่ปุ่น...");
        userInputField.getStyleClass().add("chat-input-field");
        HBox.setHgrow(userInputField, Priority.ALWAYS);
        userInputField.setOnAction(e -> handleSendMessage());
        this.sendButton = createSendButton();
        sendButton.setOnAction(e -> handleSendMessage());
        HBox inputBox = new HBox(10, userInputField, sendButton);
        inputBox.setAlignment(Pos.CENTER);
        inputBox.setPadding(new Insets(10, 20, 20, 20));
        inputBox.setStyle("-fx-background-color: white;");

        addAiMessage("こんにちは！何か話しましょうか？", "(สวัสดี! เรามาคุยอะไรกันหน่อยไหม?)");

        rootLayout.getChildren().addAll(header, scrollPane, inputBox);
        this.scene = new Scene(rootLayout, 600, 700);
        loadStylesheet();
    }

    private void handleSendMessage() {
        String userInput = userInputField.getText().trim();
        if (userInput.isEmpty()) return;
        addUserMessage(userInput);
        userInputField.clear();
        showLoadingIndicator(true);
        aiService.getAiResponse(userInput).thenAccept(apiResponse -> {
            Platform.runLater(() -> {
                showLoadingIndicator(false);
                parseAndDisplayAiResponse(apiResponse);
            });
        });
    }

    private void parseAndDisplayAiResponse(String apiResponse) {
        try {
            JSONObject fullResponse = new JSONObject(apiResponse);
            String rawText = fullResponse.getJSONArray("candidates").getJSONObject(0).getJSONObject("content").getJSONArray("parts").getJSONObject(0).getString("text");

            // ค้นหา JSON ภายในข้อความที่ AI ส่งกลับมา
            int startIndex = rawText.indexOf('{');
            int endIndex = rawText.lastIndexOf('}');

            if (startIndex != -1 && endIndex != -1 && endIndex > startIndex) {
                String jsonText = rawText.substring(startIndex, endIndex + 1);
                JSONObject structuredResponse = new JSONObject(jsonText);
                boolean isCorrect = structuredResponse.getBoolean("is_correct");
                String aiReply = structuredResponse.getString("response");
                String translation = structuredResponse.optString("translation", "");

                if (isCorrect) {
                    addAiMessage(aiReply, translation);
                } else {
                    String correction = structuredResponse.getString("correction");
                    String explanation = structuredResponse.getString("explanation");
                    addCorrectionMessage(correction, explanation, aiReply, translation);
                }
            } else {
                addAiMessage(rawText, "(ไม่สามารถประมวลผลคำแปลได้)");
            }
        } catch (Exception e) {
            e.printStackTrace();
            addAiMessage("ขออภัยค่ะ เกิดข้อผิดพลาดในการประมวลผล", "(Parsing Error)");
        }
    }

    private void addUserMessage(String message) {
        Label messageLabel = new Label(message);
        messageLabel.setWrapText(true);
        messageLabel.getStyleClass().add("chat-bubble-user");
        HBox messageContainer = new HBox(messageLabel);
        messageContainer.setAlignment(Pos.CENTER_RIGHT);
        chatHistoryBox.getChildren().add(messageContainer);
        scrollToBottom();
    }

    private void addAiMessage(String message, String translation) {
        Label messageLabel = new Label(message);
        messageLabel.setWrapText(true);
        Label translationLabel = new Label(translation);
        translationLabel.setWrapText(true);
        translationLabel.getStyleClass().add("chat-bubble-ai-translation");

        VBox messageBubble = new VBox(5, messageLabel, translationLabel);
        messageBubble.getStyleClass().add("chat-bubble-ai");

        HBox messageContainer = new HBox(messageBubble);
        messageContainer.setAlignment(Pos.CENTER_LEFT);
        chatHistoryBox.getChildren().add(messageContainer);
        scrollToBottom();
    }

    private void addCorrectionMessage(String correction, String explanation, String reply, String translation) {
        VBox correctionBox = new VBox(5);
        correctionBox.getStyleClass().add("chat-bubble-correction");
        Label correctionHeader = new Label("📝 แบบที่ถูกต้องคือ:");
        correctionHeader.setStyle("-fx-font-weight: bold;");
        Label correctionText = new Label(correction);
        correctionText.setWrapText(true);
        Label explanationHeader = new Label("คำอธิบาย:");
        explanationHeader.setStyle("-fx-font-weight: bold; -fx-padding-top: 5px;");
        Label explanationText = new Label(explanation);
        explanationText.setWrapText(true);
        correctionBox.getChildren().addAll(correctionHeader, correctionText, explanationHeader, explanationText);
        HBox correctionContainer = new HBox(correctionBox);
        correctionContainer.setAlignment(Pos.CENTER_LEFT);
        chatHistoryBox.getChildren().add(correctionContainer);

        addAiMessage(reply, translation);
    }

    private void showLoadingIndicator(boolean isLoading) {
        if (isLoading) {
            HBox loadingContainer = new HBox();
            loadingContainer.setId("loading-indicator");
            loadingContainer.setAlignment(Pos.CENTER_LEFT);
            ProgressIndicator pi = new ProgressIndicator();
            pi.setPrefSize(25, 25);
            loadingContainer.getChildren().add(pi);
            chatHistoryBox.getChildren().add(loadingContainer);
        } else {
            chatHistoryBox.getChildren().removeIf(node -> "loading-indicator".equals(node.getId()));
        }
        scrollToBottom();
    }

    private void scrollToBottom() {
        Platform.runLater(() -> scrollPane.setVvalue(1.0));
    }

    private Button createBackButton(Runnable action) {
        Button backButton = new Button();
        SVGPath arrow = new SVGPath();
        arrow.setContent("M15.75 19.5L8.25 12l7.5-7.5");
        arrow.setStyle("-fx-stroke: #4B5563; -fx-stroke-width: 2;");
        backButton.setGraphic(arrow);
        backButton.getStyleClass().add("back-button");
        backButton.setOnAction(e -> action.run());
        return backButton;
    }

    private Button createSendButton() {
        Button button = new Button();
        SVGPath icon = new SVGPath();
        icon.setContent("M6 12L3.269 3.126A59.768 59.768 0 0121.485 12 59.77 59.77 0 013.27 20.876L5.999 12zm0 0h7.5");
        icon.setFill(Color.WHITE);
        button.setGraphic(icon);
        button.getStyleClass().add("send-button");
        return button;
    }

    private void loadStylesheet() {
        try {
            String cssPath = getClass().getResource("advanced-login-styles.css").toExternalForm();
            scene.getStylesheets().add(cssPath);
        } catch (Exception e) {
            System.err.println("Cannot find CSS file: advanced-login-styles.css");
        }
    }
    public Scene getScene() { return scene; }
}
