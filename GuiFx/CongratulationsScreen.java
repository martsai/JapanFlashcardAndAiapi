package GuiFx;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/**
 * CongratulationsScreen สร้าง UI สำหรับหน้าจอแสดงความยินดี
 * เมื่อผู้ใช้เรียนคำศัพท์ครบทุกคำในระดับที่เลือก
 */
public class CongratulationsScreen {

    private final Scene scene;

    /**
     * Constructor
     * @param onFinalExam Callback ที่จะทำงานเมื่อกดปุ่ม "ทำแบบทดสอบใหญ่"
     * @param onExit Callback ที่จะทำงานเมื่อกดปุ่ม "กลับไปหน้าเลือกระดับ"
     */
    public CongratulationsScreen(Runnable onFinalExam, Runnable onExit) {
        // --- Layout หลัก ---
        VBox rootLayout = new VBox(25);
        rootLayout.setAlignment(Pos.CENTER); // จัดทุกอย่างกลางหน้าจอ
        rootLayout.getStyleClass().add("root");

        // --- UI Components ---
        Label congratsLabel = new Label("🎉 ยินดีด้วย! 🎉");
        congratsLabel.setStyle("-fx-font-size: 48px; -fx-font-weight: bold;");

        Label messageLabel = new Label("คุณเรียนรู้คำศัพท์ในระดับนี้ครบทั้งหมดแล้ว");
        messageLabel.setStyle("-fx-font-size: 18px;");

        // ปุ่มสำหรับทำแบบทดสอบใหญ่
        Button finalExamButton = new Button("ทำแบบทดสอบใหญ่ (50 ข้อ)");
        finalExamButton.getStyleClass().add("start-button");
        finalExamButton.setOnAction(e -> onFinalExam.run()); // เชื่อมปุ่มกับ Callback

        // ปุ่มสำหรับกลับไปหน้าเลือกด่าน
        Button backButton = new Button("กลับไปหน้าเลือกระดับ");
        backButton.getStyleClass().add("cancel-button");
        backButton.setOnAction(e -> onExit.run()); // เชื่อมปุ่มกับ Callback

        // --- ประกอบร่าง Layout ---
        rootLayout.getChildren().addAll(congratsLabel, messageLabel, finalExamButton, backButton);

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