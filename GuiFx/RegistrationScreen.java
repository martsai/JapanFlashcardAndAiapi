package GuiFx;

import controller.RegistrationController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

/**
 * RegistrationScreen สร้าง UI สำหรับหน้าสมัครสมาชิก
 * คลาสนี้รับผิดชอบการสร้างและจัดวาง UI เท่านั้น
 * Logic การทำงานถูกจัดการโดย RegistrationController
 */
public class RegistrationScreen {

    private final Scene scene;

    /**
     * Constructor รับ RegistrationController เพื่อเชื่อม Logic กับ UI
     * @param controller Controller ที่จัดการการสมัครสมาชิก
     */
    public RegistrationScreen(RegistrationController controller) {
        // --- Layout หลัก ---
        VBox rootLayout = new VBox();
        rootLayout.setAlignment(Pos.CENTER);
        rootLayout.getStyleClass().add("root");

        // --- การ์ดสำหรับฟอร์ม ---
        VBox card = new VBox(15);
        card.setId("login-card"); // ใช้ style ร่วมกับ login card
        card.setPadding(new Insets(30, 40, 30, 40));
        card.setMaxWidth(420);

        // --- UI Components ---
        Label title = new Label("สร้างบัญชีผู้ใช้ใหม่");
        title.setId("title-label");

        TextField usernameField = new TextField();
        usernameField.setPromptText("ชื่อผู้ใช้");
        TextField emailField = new TextField();
        emailField.setPromptText("อีเมล");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("รหัสผ่าน");
        PasswordField confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("ยืนยันรหัสผ่าน");

        Button registerButton = new Button("สมัครสมาชิก");
        registerButton.setId("login-button"); // ใช้ style ร่วมกับ login button
        registerButton.setMaxWidth(Double.MAX_VALUE);

        Label backToLoginLink = new Label("มีบัญชีอยู่แล้ว? กลับไปเข้าสู่ระบบ");
        backToLoginLink.getStyleClass().add("link-label");
        backToLoginLink.setStyle("-fx-font-size: 14px; -fx-padding-top: 10px;");

        // --- เชื่อมต่อ UI กับ Controller ---
        // ส่ง UI Components ที่จำเป็นไปให้ Controller จัดการ Logic
        controller.initialize(registerButton, usernameField, emailField, passwordField, confirmPasswordField, backToLoginLink);

        // --- ประกอบร่าง Layout ---
        card.getChildren().addAll(title, usernameField, emailField, passwordField, confirmPasswordField, registerButton, backToLoginLink);
        rootLayout.getChildren().add(card);

        // --- สร้าง Scene และโหลด CSS ---
        this.scene = new Scene(rootLayout, 600, 750);
        loadStylesheet();
    }

    /**
     * คืนค่า Scene ที่สร้างขึ้น
     * @return Scene ของหน้าสมัครสมาชิก
     */
    public Scene getScene() {
        return scene;
    }

    /**
     * โหลดไฟล์ CSS
     */
    private void loadStylesheet() {
        try {
            String cssPath = getClass().getResource("advanced-login-styles.css").toExternalForm();
            this.scene.getStylesheets().add(cssPath);
        } catch (Exception e) {
            System.err.println("CRITICAL ERROR: Cannot find CSS file 'advanced-login-styles.css' in package guifx");
        }
    }
}