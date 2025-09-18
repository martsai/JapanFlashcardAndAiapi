package controller;

import org.mindrot.jbcrypt.BCrypt; // Library สำหรับการเข้ารหัสและตรวจสอบรหัสผ่าน
import javafx.scene.control.*;
import Main.User;
import repository.UserRepostory;
import java.util.Optional;

/**
 * LoginController ทำหน้าที่ควบคุมตรรกะ (Logic) ของหน้า Login ทั้งหมด
 * เช่น การตรวจสอบข้อมูลที่ผู้ใช้กรอก, การยืนยันตัวตน, และการนำทางไปยังหน้าอื่น
 */
public class LoginController {

    // --- Fields: ตัวแปรที่ใช้ภายในคลาส ---

    private final UserRepostory userRepository; // แหล่งข้อมูลสำหรับจัดการข้อมูลผู้ใช้
    private final Runnable onLoginSuccess; // Callback ที่จะถูกเรียกเมื่อล็อกอินสำเร็จ
    private final Runnable onNavigateToRegister; // Callback ที่จะถูกเรียกเมื่อผู้ใช้คลิกปุ่มไปหน้าสมัครสมาชิก

    /**
     * Constructor: ตั้งค่า Controller พร้อมกับ Dependencies ที่จำเป็น
     * @param userRepository Repository สำหรับเข้าถึงข้อมูลผู้ใช้
     * @param onLoginSuccess ฟังก์ชันที่จะทำงานเมื่อล็อกอินสำเร็จ
     * @param onNavigateToRegister ฟังก์ชันที่จะทำงานเมื่อต้องการไปหน้าสมัครสมาชิก
     */
    public LoginController(UserRepostory userRepository, Runnable onLoginSuccess, Runnable onNavigateToRegister) {
        this.userRepository = userRepository;
        this.onLoginSuccess = onLoginSuccess;
        this.onNavigateToRegister = onNavigateToRegister;
    }

    /**
     * เมธอดสำหรับเชื่อมต่อ Logic ของ Controller เข้ากับ UI Components จาก View
     * @param loginButton ปุ่มล็อกอิน
     * @param userField ช่องกรอกชื่อผู้ใช้
     * @param passField ช่องกรอกรหัสผ่าน
     * @param signupLink ลิงก์สำหรับไปหน้าสมัครสมาชิก
     */
    public void initialize(Button loginButton, TextField userField, PasswordField passField, Label signupLink) {
        // กำหนดให้เมื่อมีการกดปุ่ม loginButton ให้เรียกเมธอด handleLogin
        loginButton.setOnAction(e -> handleLogin(userField, passField));
        // กำหนดให้เมื่อมีการคลิกที่ signupLink ให้เรียก Callback onNavigateToRegister
        signupLink.setOnMouseClicked(e -> onNavigateToRegister.run());
    }

    /**
     * จัดการกระบวนการล็อกอินเมื่อผู้ใช้กดปุ่ม
     * @param userField ช่องกรอกชื่อผู้ใช้
     * @param passField ช่องกรอกรหัสผ่าน
     */
    private void handleLogin(TextField userField, PasswordField passField) {
        String username = userField.getText(); // ดึงค่าชื่อผู้ใช้จากช่องกรอก
        String passwordInput = passField.getText(); // ดึงค่ารหัสผ่านที่ผู้ใช้กรอกจากช่องกรอก

        // ค้นหาผู้ใช้จากฐานข้อมูลด้วย username ที่กรอกเข้ามา
        Optional<User> userOptional = userRepository.findByUsername(username);

        // ตรวจสอบว่ามีผู้ใช้ชื่อนี้ในระบบหรือไม่
        if (userOptional.isPresent()) {
            // ถ้ามีผู้ใช้นี้อยู่
            User foundUser = userOptional.get(); // ดึง Object User ออกมา
            String storedHash = foundUser.getPassword(); // ดึงรหัสผ่านที่ถูก "เข้ารหัส" (Hashed) จากฐานข้อมูล

            // เงื่อนไขที่ 1: ตรวจสอบรหัสผ่าน
            // ใช้ BCrypt.checkpw เพื่อเปรียบเทียบรหัสผ่านที่ผู้ใช้กรอก (passwordInput) กับรหัสผ่านที่เข้ารหัสไว้ (storedHash)
            // เงื่อนไขที่ 2: ตรวจสอบสถานะผู้ใช้
            // ใช้ foundUser.isActive() เพื่อดูว่าบัญชีนี้พร้อมใช้งานหรือไม่ (is_active เป็น true)
            if (BCrypt.checkpw(passwordInput, storedHash) && foundUser.isActive()) {
                // ถ้า "ทั้งสองเงื่อนไข" เป็นจริง -> ล็อกอินสำเร็จ
                onLoginSuccess.run(); // เรียก Callback เพื่อไปยังหน้าถัดไป
            } else {
                // ถ้าเงื่อนไขใดเงื่อนไขหนึ่งไม่เป็นจริง (รหัสผ่านผิด หรือ บัญชีไม่ active)
                showErrorAlert("เข้าสู่ระบบไม่สำเร็จ", "ชื่อผู้ใช้, รหัสผ่านไม่ถูกต้อง หรือบัญชีไม่พร้อมใช้งาน");
            }
        } else {
            // ถ้าไม่พบผู้ใช้ชื่อนี้ในฐานข้อมูล
            showErrorAlert("เข้าสู่ระบบไม่สำเร็จ", "ชื่อผู้ใช้, รหัสผ่านไม่ถูกต้อง หรือบัญชีไม่พร้อมใช้งาน");
        }
    }

    /**
     * เมธอดสำหรับแสดงหน้าต่างแจ้งเตือนข้อผิดพลาด (Error Alert)
     * @param header ข้อความส่วนหัว
     * @param content ข้อความอธิบาย
     */
    private void showErrorAlert(String header, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait(); // แสดงหน้าต่างและรอให้ผู้ใช้กดปิด
    }
}