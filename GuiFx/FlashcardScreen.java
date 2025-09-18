package GuiFx;

import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.RotateTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.transform.Rotate;
import javafx.util.Duration;
import Main.Vocabulary;
import service.GeminiApiService;

import java.util.ArrayList;
import java.util.List;

/**
 * FlashcardScreen สร้าง UI สำหรับการแสดง Flashcard คำศัพท์
 * รวมถึงการพลิกการ์ดและฟังก์ชันสร้างประโยคตัวอย่างด้วย AI
 */
public class FlashcardScreen {

    // --- Fields ---
    private final Scene scene;
    private final List<Vocabulary> wordList; // รายการคำศัพท์ทั้งหมดในรอบนี้
    private int currentIndex = 0; // ดัชนีของคำศัพท์ที่กำลังแสดง
    private boolean isFront = true; // สถานะของการ์ด (ด้านหน้า/ด้านหลัง)

    // --- UI Components ---
    private final Label progressLabel; // "คำที่ 1 / 10"
    private final Label mainTextLabel; // ข้อความหลักบนการ์ด (คันจิ/ฮิรางานะ)
    private final Label subTextLabel; // ข้อความรอง (คำแปล)
    private final StackPane cardPane; // การ์ด
    private final VBox geminiResultBox; // กล่องแสดงผลลัพธ์จาก Gemini
    private final Label geminiResultLabel; // ข้อความผลลัพธ์
    private final ProgressIndicator geminiLoadingIndicator; // วงกลมหมุนๆ ตอนรอ AI

    // --- Service ---
    private final GeminiApiService geminiService; // Service สำหรับเรียกใช้ Gemini API

    /**
     * Constructor
     * @param wordList รายการคำศัพท์ที่จะแสดง
     * @param onSessionFinished Callback ที่จะทำงานเมื่อดู Flashcard ครบทุกคำ
     */
    public FlashcardScreen(List<Vocabulary> wordList, Runnable onSessionFinished) {
        this.wordList = new ArrayList<>(wordList);
        this.geminiService = new GeminiApiService();

        // --- Layout หลัก ---
        VBox rootLayout = new VBox(20);
        rootLayout.setAlignment(Pos.TOP_CENTER);
        rootLayout.setPadding(new Insets(20));
        rootLayout.getStyleClass().add("root");

        // --- Header ---
        Label titleLabel = new Label("Flashcard " + (this.wordList.isEmpty() ? "" : this.wordList.get(0).getJlptLevel()));
        titleLabel.setStyle("-fx-font-size: 28px; -fx-font-weight: bold;");
        HBox header = new HBox(titleLabel);
        header.setAlignment(Pos.CENTER);

        // --- Progress Label ---
        this.progressLabel = new Label();
        progressLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #6B7280;");

        // --- Flashcard ---
        this.cardPane = new StackPane();
        cardPane.getStyleClass().add("flashcard");
        cardPane.setMaxSize(450, 250);

        this.mainTextLabel = new Label();
        mainTextLabel.getStyleClass().add("flashcard-main-text");
        this.subTextLabel = new Label();
        subTextLabel.getStyleClass().add("flashcard-sub-text");

        VBox cardContent = new VBox(15, mainTextLabel, subTextLabel);
        cardContent.setAlignment(Pos.CENTER);
        cardPane.getChildren().add(cardContent);
        cardPane.setOnMouseClicked(e -> flipCard()); // คลิกที่การ์ดเพื่อพลิก

        // --- Control Buttons (ย้อนกลับ/ถัดไป) ---
        Button prevButton = new Button("ย้อนกลับ");
        prevButton.getStyleClass().add("cancel-button");
        prevButton.setOnAction(e -> showPreviousCard());

        Button nextButton = new Button("ถัดไป");
        nextButton.setStyle("-fx-background-color: #6366f1; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 16px; -fx-padding: 12px 40px; -fx-background-radius: 8px; -fx-cursor: hand;");
        nextButton.setOnAction(e -> {
            if (currentIndex < wordList.size() - 1) {
                showNextCard(); // ถ้ายังไม่ถึงการ์ดใบสุดท้าย -> ไปใบถัดไป
            } else {
                onSessionFinished.run(); // ถ้าถึงใบสุดท้ายแล้ว -> เรียก Callback เพื่อไปหน้า Quiz
            }
        });

        HBox controlButtons = new HBox(15, prevButton, nextButton);
        controlButtons.setAlignment(Pos.CENTER);

        // --- Gemini Button & Result Area ---
        Button geminiButton = new Button("✨ สร้างประโยคตัวอย่าง");
        geminiButton.getStyleClass().add("gemini-button");
        geminiButton.setMaxWidth(Double.MAX_VALUE);
        geminiButton.setOnAction(e -> generateExampleSentence());

        this.geminiLoadingIndicator = new ProgressIndicator();
        geminiLoadingIndicator.setVisible(false);
        this.geminiResultLabel = new Label();
        geminiResultLabel.setWrapText(true);
        geminiResultLabel.getStyleClass().add("gemini-result-text");
        this.geminiResultBox = new VBox(10, geminiLoadingIndicator, geminiResultLabel);
        geminiResultBox.setAlignment(Pos.CENTER);
        geminiResultBox.getStyleClass().add("gemini-result-box");
        geminiResultBox.setVisible(false); // ซ่อนไว้ก่อน
        geminiResultBox.setManaged(false); // ไม่จองพื้นที่เมื่อถูกซ่อน

        // --- ประกอบร่าง Layout ---
        rootLayout.getChildren().addAll(header, progressLabel, cardPane, controlButtons, geminiButton, geminiResultBox);
        this.scene = new Scene(rootLayout, 600, 700);
        loadStylesheet();

        updateCard(); // แสดงข้อมูลของการ์ดใบแรก
    }

    /**
     * อัปเดตข้อมูลบนการ์ดให้ตรงกับคำศัพท์ปัจจุบัน (currentIndex)
     * และรีเซ็ตการ์ดให้กลับมาอยู่ด้านหน้าเสมอ
     */
    private void updateCard() {
        if (wordList.isEmpty() || currentIndex >= wordList.size()) return;

        Vocabulary currentVocab = wordList.get(currentIndex);
        isFront = true; // รีเซ็ตสถานะเป็นด้านหน้า

        // ด้านหน้าของการ์ด: แสดงคันจิ (ถ้ามี) หรือฮิรางานะ
        String mainDisplay = (currentVocab.getKanji() != null && !currentVocab.getKanji().isEmpty()) ? currentVocab.getKanji() : currentVocab.getHiragana();
        mainTextLabel.setText(mainDisplay);
        subTextLabel.setText(""); // ด้านหน้าไม่มีข้อความรอง

        progressLabel.setText(String.format("คำที่ %d / %d", currentIndex + 1, wordList.size()));

        // ซ่อนผลลัพธ์ของ Gemini เมื่อเปลี่ยนการ์ด
        geminiResultBox.setVisible(false);
        geminiResultBox.setManaged(false);
    }

    /**
     * จัดการการพลิกการ์ดพร้อม Animation
     */
    private void flipCard() {
        if (wordList.isEmpty()) return;

        Vocabulary currentVocab = wordList.get(currentIndex);
        RotateTransition rotater = createRotater(cardPane); // สร้าง animation

        // เมื่อ animation จบ ให้สลับข้อมูลบนการ์ด
        rotater.setOnFinished(e -> {
            if (isFront) {
                // ถ้าปัจจุบันเป็นด้านหน้า -> พลิกไปด้านหลัง
                // ด้านหลัง: แสดง ฮิรางานะ/โรมันจิ และคำแปล
                mainTextLabel.setText(currentVocab.getHiragana() + "  •  " + currentVocab.getRomaji());
                subTextLabel.setText(currentVocab.getTranslation());
                subTextLabel.getStyleClass().setAll("flashcard-translation-text");
            } else {
                // ถ้าปัจจุบันเป็นด้านหลัง -> พลิกกลับไปด้านหน้า
                subTextLabel.getStyleClass().setAll("flashcard-sub-text");
                updateCard(); // เรียก updateCard() เพื่อรีเซ็ตข้อมูลเป็นด้านหน้า
            }
            isFront = !isFront; // สลับสถานะ
        });
        rotater.play(); // เริ่มเล่น animation
    }

    /**
     * เรียกใช้ Gemini API เพื่อสร้างประโยคตัวอย่าง
     */
    private void generateExampleSentence() {
        if (wordList.isEmpty()) return;
        Vocabulary currentVocab = wordList.get(currentIndex);
        String word = (currentVocab.getKanji() != null && !currentVocab.getKanji().isEmpty()) ? currentVocab.getKanji() : currentVocab.getHiragana();

        // --- อัปเดต UI ให้อยู่ในสถานะ "กำลังโหลด" ---
        geminiResultLabel.setText("");
        geminiLoadingIndicator.setVisible(true);
        geminiResultBox.setManaged(true);
        geminiResultBox.setVisible(true);

        // --- เรียกใช้ Service (ทำงานแบบ Asynchronous) ---
        // thenAccept จะทำงานเมื่อ API ตอบกลับมาสำเร็จ
        geminiService.generateExampleSentence(word).thenAccept(sentence -> {
            // การอัปเดต UI ต้องทำใน JavaFX Application Thread เสมอ -> ใช้ Platform.runLater
            Platform.runLater(() -> {
                geminiLoadingIndicator.setVisible(false); // ซ่อนตัวโหลด
                geminiResultLabel.setText(sentence); // แสดงผลลัพธ์

                // เพิ่ม animation Fade-in ให้ผลลัพธ์
                FadeTransition ft = new FadeTransition(Duration.millis(500), geminiResultLabel);
                ft.setFromValue(0.0);
                ft.setToValue(1.0);
                ft.play();
            });
        });
    }

    /**
     * ไปยังการ์ดใบถัดไป
     */
    private void showNextCard() {
        if (currentIndex < wordList.size() - 1) {
            currentIndex++;
            updateCard();
        }
    }

    /**
     * ย้อนกลับไปยังการ์ดใบก่อนหน้า
     */
    private void showPreviousCard() {
        if (currentIndex > 0) {
            currentIndex--;
            updateCard();
        }
    }

    /**
     * Helper method สำหรับสร้าง Animation การหมุน (RotateTransition)
     */
    private RotateTransition createRotater(Node card) {
        RotateTransition rotater = new RotateTransition(Duration.millis(500), card);
        rotater.setAxis(Rotate.Y_AXIS); // หมุนตามแกน Y
        rotater.setFromAngle(0);
        rotater.setToAngle(360);
        rotater.setInterpolator(Interpolator.EASE_BOTH); // ทำให้การหมุนสมูท
        rotater.setCycleCount(1);
        return rotater;
    }

    /**
     * โหลดไฟล์ CSS
     */
    private void loadStylesheet() {
        try {
            String cssPath = getClass().getResource("advanced-login-styles.css").toExternalForm();
            scene.getStylesheets().add(cssPath);
        } catch (Exception e) {
            System.err.println("Cannot find CSS file: advanced-login-styles.css");
        }
    }

    /**
     * คืนค่า Scene
     */
    public Scene getScene() { return scene; }
}