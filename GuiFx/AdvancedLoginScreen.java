package GuiFx;

import controller.LoginController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * AdvancedLoginScreen สร้างหน้าจอ UI สำหรับการเข้าสู่ระบบ
 * หน้าที่ของคลาสนี้คือการ "สร้างและจัดวาง" UI Components เท่านั้น
 * ส่วน Logic การทำงานจะถูกจัดการโดย LoginController
 */
public class AdvancedLoginScreen {
    private final Scene scene;

    /**
     * Constructor รับ LoginController เข้ามาเพื่อเชื่อมต่อ Logic กับ UI
     * @param controller Controller ที่จัดการการทำงานของหน้า Login
     */
    public AdvancedLoginScreen(LoginController controller) {
        // --- Layout หลัก ---
        VBox rootLayout = new VBox();
        rootLayout.setAlignment(Pos.CENTER);
        rootLayout.getStyleClass().add("root"); // ใช้ style class จาก CSS

        // --- การ์ดสำหรับฟอร์ม Login ---
        VBox loginCard = new VBox(20);
        loginCard.setId("login-card"); // ใช้ ID Selector จาก CSS
        loginCard.setPadding(new Insets(40));
        loginCard.setMaxWidth(420);

        // --- ส่วนหัวเรื่อง ---
        Label titleLabel = new Label("เข้าสู่ระบบ");
        titleLabel.setId("title-label");
        Label subtitleLabel = new Label("ยินดีต้อนรับกลับมา! กรุณากรอกข้อมูลของคุณ");
        subtitleLabel.getStyleClass().add("subtitle-label");
        VBox headerBox = new VBox(5, titleLabel, subtitleLabel);
        headerBox.setAlignment(Pos.CENTER);

        // --- ช่องกรอกชื่อผู้ใช้ ---
        Label userLabel = new Label("ชื่อผู้ใช้");
        userLabel.getStyleClass().add("form-label");
        TextField userTextField = new TextField();
        userTextField.setPromptText("กรอกชื่อผู้ใช้ของคุณ");
        VBox userBox = new VBox(8, userLabel, userTextField);

        // --- ช่องกรอกรหัสผ่าน ---
        Label passLabel = new Label("รหัสผ่าน");
        passLabel.getStyleClass().add("form-label");
        Label forgotPassLink = new Label("ลืมรหัสผ่าน?");
        forgotPassLink.getStyleClass().add("link-label");
        Region spacer = new Region(); // ตัวสร้างช่องว่าง
        HBox.setHgrow(spacer, Priority.ALWAYS); // ทำให้ spacer ขยายเต็มที่
        // จัดวาง "รหัสผ่าน" และ "ลืมรหัสผ่าน?" ให้อยู่คนละฝั่ง
        HBox passHeaderBox = new HBox(passLabel, spacer, forgotPassLink);
        passHeaderBox.setAlignment(Pos.CENTER_LEFT);

        PasswordField passTextField = new PasswordField();
        passTextField.setPromptText("กรอกรหัสผ่านของคุณ");
        VBox passBox = new VBox(8, passHeaderBox, passTextField);

        // --- ปุ่ม Login ---
        Button loginButton = new Button("เข้าสู่ระบบ");
        loginButton.setId("login-button");
        loginButton.setMaxWidth(Double.MAX_VALUE); // ทำให้ปุ่มกว้างเต็มการ์ด

        // --- ลิงก์ไปหน้าสมัครสมาชิก ---
        Label noAccountLabel = new Label("ยังไม่มีบัญชี? ");
        noAccountLabel.getStyleClass().add("subtitle-label");
        Label signupLink = new Label("สมัครสมาชิก");
        signupLink.getStyleClass().add("link-label");
        HBox signupBox = new HBox(noAccountLabel, signupLink);
        signupBox.setAlignment(Pos.CENTER);

        // --- เชื่อมต่อ UI กับ Controller ---
        // ส่ง UI Components ที่ต้องมีปฏิสัมพันธ์ (ปุ่ม, ช่องกรอก) ไปให้ Controller จัดการ
        controller.initialize(loginButton, userTextField, passTextField, signupLink);

        // --- ประกอบร่าง Layout ---
        loginCard.getChildren().addAll(headerBox, userBox, passBox, loginButton, signupBox);
        rootLayout.getChildren().add(loginCard);

        // --- สร้าง Scene และโหลด CSS ---
        this.scene = new Scene(rootLayout, 600, 750);
        loadStylesheet();
    }

    /**
     * เมธอดสำหรับคืนค่า Scene ที่สร้างขึ้น
     * @return Scene ของหน้า Login
     */
    public Scene getScene() {
        return scene;
    }

    /**
     * โหลดไฟล์ CSS เพื่อนำสไตล์มาใช้กับ Scene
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