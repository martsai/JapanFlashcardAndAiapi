package controller;

import org.mindrot.jbcrypt.BCrypt; // Library สำหรับการเข้ารหัสรหัสผ่าน
import javafx.scene.control.*;
import repository.UserRepostory;
import java.sql.SQLException;

/**
 * RegistrationController จัดการตรรกะสำหรับการสมัครสมาชิกของผู้ใช้ใหม่
 */
public class RegistrationController {

    // --- Fields: ตัวแปรที่ใช้ภายในคลาส ---

    private final UserRepostory userRepository; // แหล่งข้อมูลสำหรับบันทึกข้อมูลผู้ใช้
    private final Runnable onRegistrationSuccess; // Callback ที่จะถูกเรียกเมื่อสมัครสมาชิกสำเร็จ
    private final Runnable onNavigateBackToLogin; // Callback ที่จะถูกเรียกเมื่อต้องการกลับไปหน้าล็อกอิน

    /**
     * Constructor: ตั้งค่า Controller
     * @param userRepository Repository สำหรับจัดการข้อมูลผู้ใช้
     * @param onRegistrationSuccess ฟังก์ชันที่จะทำงานเมื่อสมัครสมาชิกสำเร็จ
     * @param onNavigateBackToLogin ฟังก์ชันที่จะทำงานเมื่อต้องการกลับไปหน้า Login
     */
    public RegistrationController(UserRepostory userRepository, Runnable onRegistrationSuccess, Runnable onNavigateBackToLogin) {
        this.userRepository = userRepository;
        this.onRegistrationSuccess = onRegistrationSuccess;
        this.onNavigateBackToLogin = onNavigateBackToLogin;
    }

    /**
     * เชื่อมต่อ Logic ของ Controller เข้ากับ UI Components จาก View
     * @param registerButton ปุ่มสมัครสมาชิก
     * @param userField ช่องกรอกชื่อผู้ใช้
     * @param emailField ช่องกรอกอีเมล
     * @param passField ช่องกรอกรหัสผ่าน
     * @param confirmPassField ช่องยืนยันรหัสผ่าน
     * @param backLink ลิงก์สำหรับกลับไปหน้าล็อกอิน
     */
    public void initialize(Button registerButton, TextField userField, TextField emailField, PasswordField passField, PasswordField confirmPassField, Label backLink) {
        // เมื่อกดปุ่ม registerButton ให้เรียกเมธอด handleRegistration
        registerButton.setOnAction(e -> handleRegistration(userField, emailField, passField, confirmPassField));
        // เมื่อคลิกที่ backLink ให้เรียก Callback onNavigateBackToLogin
        backLink.setOnMouseClicked(e -> onNavigateBackToLogin.run());
    }

    /**
     * จัดการกระบวนการสมัครสมาชิก
     * @param userField ช่องกรอกชื่อผู้ใช้
     * @param emailField ช่องกรอกอีเมล
     * @param passField ช่องกรอกรหัสผ่าน
     * @param confirmPassField ช่องยืนยันรหัสผ่าน
     */
    private void handleRegistration(TextField userField, TextField emailField, PasswordField passField, PasswordField confirmPassField) {
        // ดึงข้อมูลจากฟอร์ม
        String username = userField.getText();
        String email = emailField.getText();
        String password = passField.getText();
        String confirmPass = confirmPassField.getText();

        // --- Validation: การตรวจสอบความถูกต้องของข้อมูล ---

        // 1. ตรวจสอบว่ามีช่องว่างหรือไม่
        if (username.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPass.isEmpty()) {
            showErrorAlert("ข้อมูลไม่ครบถ้วน", "กรุณากรอกข้อมูลให้ครบทุกช่อง");
            return; // หยุดการทำงาน
        }
        // 2. ตรวจสอบว่ารหัสผ่านและยืนยันรหัสผ่านตรงกันหรือไม่
        if (!password.equals(confirmPass)) {
            showErrorAlert("สมัครสมาชิกไม่สำเร็จ", "รหัสผ่านและการยืนยันรหัสผ่านไม่ตรงกัน");
            return; // หยุดการทำงาน
        }
        // 3. ตรวจสอบว่าชื่อผู้ใช้นี้มีในระบบแล้วหรือยัง
        if (userRepository.findByUsername(username).isPresent()) {
            showErrorAlert("สมัครสมาชิกไม่สำเร็จ", "ชื่อผู้ใช้นี้มีผู้ใช้งานแล้ว");
            return; // หยุดการทำงาน
        }

        // --- ถ้าข้อมูลถูกต้องทั้งหมด ---
        try {
            // 2. ทำการ "Hash" รหัสผ่านที่ผู้ใช้กรอกก่อนบันทึก
            // BCrypt.gensalt() คือการสร้าง "salt" แบบสุ่ม เพื่อให้ hash ที่ได้มีความปลอดภัยสูง
            String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());

            // 3. บันทึกข้อมูลผู้ใช้ใหม่ลงฐานข้อมูล โดยใช้รหัสผ่านที่ถูก Hash แล้ว
            userRepository.save(username, hashedPassword, email);

            // แสดงข้อความแจ้งว่าสำเร็จ
            showSuccessAlert("สมัครสมาชิกสำเร็จ!", "คุณสามารถใช้บัญชีนี้เพื่อเข้าสู่ระบบได้แล้ว");
            // เรียก Callback เพื่อกลับไปหน้าล็อกอินโดยอัตโนมัติ
            onRegistrationSuccess.run();
        } catch (SQLException e) {
            // จัดการกรณีที่เกิดข้อผิดพลาดในการเชื่อมต่อหรือบันทึกข้อมูลลงฐานข้อมูล
            showErrorAlert("เกิดข้อผิดพลาด", "ไม่สามารถบันทึกข้อมูลลงฐานข้อมูลได้");
        }
    }

    /**
     * เมธอดสำหรับแสดงหน้าต่างแจ้งเตือนข้อผิดพลาด
     */
    private void showErrorAlert(String header, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    /**
     * เมธอดสำหรับแสดงหน้าต่างแจ้งเตือนเมื่อทำรายการสำเร็จ
     */
    private void showSuccessAlert(String header, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
}