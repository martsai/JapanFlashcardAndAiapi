package GuiFx;

import controller.QuizController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

/**
 * QuizScreen สร้าง UI สำหรับหน้าทำแบบทดสอบ (Quiz)
 * คลาสนี้ทำหน้าที่เป็น "View" โดยจะสร้าง UI components
 * และส่งต่อไปให้ QuizController เป็นผู้ควบคุมการทำงานทั้งหมด
 */
public class QuizScreen {

    private final Scene scene;

    /**
     * Constructor รับ QuizController เพื่อให้ Controller สามารถควบคุม UI ได้
     * @param controller Controller ที่มี Logic ของ Quiz
     */
    public QuizScreen(QuizController controller) {
        // --- Layout หลัก ---
        VBox rootLayout = new VBox(20);
        rootLayout.setAlignment(Pos.TOP_CENTER);
        rootLayout.setPadding(new Insets(30));
        rootLayout.getStyleClass().add("root");

        // --- สร้าง UI Components ที่จำเป็นสำหรับหน้า Quiz ---

        // ส่วนแสดงความคืบหน้า
        Label progressTextLabel = new Label(); // "คำถามที่ 1 / 10"
        ProgressBar progressBar = new ProgressBar(0);
        progressBar.setMaxWidth(Double.MAX_VALUE);
        progressBar.getStyleClass().add("quiz-progress-bar");
        VBox progressBox = new VBox(5, progressTextLabel, progressBar);

        // การ์ดแสดงคำถาม
        Label questionLabel = new Label(); // "日本語"
        questionLabel.getStyleClass().add("quiz-question-text");
        VBox questionCard = new VBox(questionLabel);
        questionCard.getStyleClass().add("flashcard");
        questionCard.setAlignment(Pos.CENTER);
        questionCard.setPrefHeight(200);

        // พื้นที่สำหรับวางปุ่มตัวเลือก
        GridPane optionsGrid = new GridPane();
        optionsGrid.setAlignment(Pos.CENTER);
        optionsGrid.setHgap(15); // ระยะห่างแนวนอนระหว่างปุ่ม
        optionsGrid.setVgap(15); // ระยะห่างแนวตั้งระหว่างปุ่ม

        // --- จุดสำคัญ: ส่ง UI Components ทั้งหมดไปให้ Controller จัดการ ---
        // QuizScreen ไม่ได้กำหนดค่าเริ่มต้นหรือ Event handling เอง
        // แต่ยกหน้าที่ทั้งหมดให้ Controller ผ่านเมธอด initialize
        controller.initialize(progressTextLabel, progressBar, questionLabel, optionsGrid);

        // --- ประกอบร่าง Layout ---
        rootLayout.getChildren().addAll(progressBox, questionCard, optionsGrid);

        // --- สร้าง Scene และโหลด CSS ---
        this.scene = new Scene(rootLayout, 600, 700);
        loadStylesheet();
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