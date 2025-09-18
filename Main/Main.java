package Main;

import controller.FlashcardManager;
import controller.LoginController;
import controller.RegistrationController;
import GuiFx.*;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import repository.UserRepostory;
import repository.VocabularyRepository;

/**
 * คลาส Main เป็น Entry Point หลักของแอปพลิเคชัน JavaFX
 * ทำหน้าที่สร้างและเชื่อมต่อส่วนประกอบทั้งหมดของโปรแกรม (MVC)
 * และจัดการการสลับหน้าจอ (Scene Navigation)
 */
public class Main extends Application {

    // หน้าต่างหลักของโปรแกรม
    private Stage primaryStage;

    // --- Scenes ---
    // เก็บ Scene ของแต่ละหน้าไว้ในตัวแปร เพื่อให้สลับหน้าได้รวดเร็วโดยไม่ต้องสร้างใหม่ทุกครั้ง
    private Scene loginScene;
    private Scene registrationScene;
    private Scene mainAppScene;
    private Scene levelSelectionScene;
    private Scene conversationScene;

    // --- Backend Repositories ---
    // ตัวจัดการการเชื่อมต่อและดึงข้อมูลจากฐานข้อมูล
    private UserRepostory userRepository;
    private VocabularyRepository vocabRepository;

    /**
     * เมธอด start() เป็นจุดเริ่มต้นของ JavaFX Application Lifecycle
     * จะถูกเรียกโดยอัตโนมัติเมื่อโปรแกรมเริ่มทำงาน
     * @param primaryStage หน้าต่างหลักที่ JavaFX สร้างให้
     */
    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        primaryStage.setTitle("Japanese Learning App");

        // --- 1. สร้าง Backend (Data Layer) ---
        // สร้าง Object สำหรับจัดการข้อมูลผู้ใช้และคำศัพท์
        this.userRepository = new UserRepostory();
        this.vocabRepository = new VocabularyRepository();

        // --- 2. สร้าง Controllers (Logic Layer) ---
        // สร้าง Controller สำหรับหน้า Login และส่งสิ่งที่จำเป็นเข้าไป:
        // - userRepository: เพื่อให้ Controller ตรวจสอบข้อมูลผู้ใช้ได้
        // - this::showMainAppScreen: คือ Callback (Method Reference) ที่จะถูกเรียกเมื่อ Login สำเร็จ
        // - this::showRegistrationScreen: คือ Callback ที่จะถูกเรียกเมื่อต้องการไปหน้าสมัครสมาชิก
        LoginController loginController = new LoginController(userRepository, this::showMainAppScreen, this::showRegistrationScreen);

        // สร้าง Controller สำหรับหน้าสมัครสมาชิก
        RegistrationController registrationController = new RegistrationController(userRepository, this::showLoginScreen, this::showLoginScreen);

        // --- 3. สร้าง Views (Presentation Layer) และฉีด Dependencies เข้าไป ---
        // สร้าง View ของหน้า Login และ "ฉีด" loginController เข้าไป เพื่อให้ View เชื่อมต่อกับ Logic ได้
        AdvancedLoginScreen loginView = new AdvancedLoginScreen(loginController);
        RegistrationScreen registrationView = new RegistrationScreen(registrationController);
        JapanMain mainAppView = new JapanMain(); // หน้าหลักยังไม่มี Controller ในตอนนี้

        // สร้าง View ของหน้าเลือกระดับ และส่ง Callback เข้าไป:
        // - this::showMainAppScreen: คำสั่งเมื่อกดย้อนกลับ
        // - this::startFlashcardSession: คำสั่งเมื่อกดเริ่มเรียน
        LevelSelectionScreen levelSelectionView = new LevelSelectionScreen(
                this::showMainAppScreen,
                this::startFlashcardSession
        );
        ConversationScreen conversationView = new ConversationScreen(this::showMainAppScreen);

        // --- 4. สร้าง Scenes จาก Views ---
        // นำ View ที่สร้างเสร็จแล้ว มาสร้างเป็น Scene ที่พร้อมจะแสดงผล
        this.loginScene = loginView.getScene();
        this.registrationScene = registrationView.getScene();
        this.mainAppScene = mainAppView.createScene();
        this.levelSelectionScene = levelSelectionView.getScene();
        this.conversationScene = conversationView.getScene();

        // --- 5. เชื่อมต่อการทำงานของปุ่มในหน้าหลัก ---
        // กำหนดว่าเมื่อคลิกที่กล่องเมนูแต่ละอัน ให้เรียกเมธอดสลับหน้าจอที่เหมาะสม
        mainAppView.getVocabBox().setOnMouseClicked(e -> showLevelSelectionScreen());
        mainAppView.getGrammarBox().setOnMouseClicked(e -> System.out.println("Grammar Box Clicked!"));
        mainAppView.getChatBox().setOnMouseClicked(e -> showConversationScreen());

        // --- 6. แสดงหน้าแรก ---
        // เริ่มต้นโปรแกรมโดยการแสดงหน้า Login
        showLoginScreen();
        primaryStage.show();
    }

    // --- เมธอดสำหรับสลับหน้า (Navigation Methods) ---
    // เมธอดเหล่านี้มีหน้าที่เพียงอย่างเดียวคือการเปลี่ยน Scene บน primaryStage
    private void showLoginScreen() { primaryStage.setScene(loginScene); }
    private void showRegistrationScreen() { primaryStage.setScene(registrationScene); }
    private void showMainAppScreen() { primaryStage.setScene(mainAppScene); primaryStage.centerOnScreen(); }
    private void showLevelSelectionScreen() { primaryStage.setScene(levelSelectionScene); }
    private void showConversationScreen() { primaryStage.setScene(conversationScene); }

    /**
     * เมธอดนี้จะถูกเรียกจาก LevelSelectionScreen (ผ่าน Callback) เพื่อเริ่มวงจรการเรียนรู้
     * โดยการสร้าง "FlashcardManager" ซึ่งเป็น Controller เฉพาะกิจสำหรับจัดการเซสชันการเรียนรู้นั้นๆ
     * @param level ระดับที่เลือก (เช่น "N5")
     * @param count จำนวนคำต่อรอบที่เลือก
     */
    private void startFlashcardSession(String level, int count) {
        System.out.printf("Starting new learning session for level %s with %d words per round.\n", level, count);

        // สร้าง Manager ตัวใหม่สำหรับเซสชันนี้
        FlashcardManager manager = new FlashcardManager(
                primaryStage,       // ส่งหน้าต่างหลักไปให้ Manager ควบคุมการเปลี่ยน Scene
                vocabRepository,    // ส่งแหล่งข้อมูลคำศัพท์
                level,              // ระดับที่เลือก
                count,              // จำนวนคำต่อรอบ
                this::showLevelSelectionScreen // Callback ที่จะถูกเรียกเมื่อเรียนจบ หรือออกจากเซสชัน เพื่อกลับไปหน้าเลือกระดับ
        );
        manager.start(); // เริ่มวงจรการเรียนรู้ (แสดง Flashcard -> Quiz -> วนไปเรื่อยๆ)
    }

    /**
     * เมธอด main() เป็นจุดเริ่มต้นของ Java Application ทุกโปรแกรม
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        // launch(args) เป็นคำสั่งของ JavaFX เพื่อเริ่มการทำงานของแอปพลิเคชัน
        // ซึ่งจะไปเรียกเมธอด start() ที่เราเขียนไว้ข้างบน
        launch(args);
    }
}