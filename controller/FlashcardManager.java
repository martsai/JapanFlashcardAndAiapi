package controller;

import GuiFx.CongratulationsScreen;
import GuiFx.FlashcardScreen;
import GuiFx.QuizScreen;
import javafx.stage.Stage;
import Main.Vocabulary;
import repository.VocabularyRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * FlashcardManager ทำหน้าที่ควบคุมกระบวนการเรียนรู้คำศัพท์ในแต่ละระดับ (Level)
 * จัดการการแสดง Flashcard, การทำแบบทดสอบ (Quiz), และติดตามคำศัพท์ที่เรียนรู้ไปแล้ว
 */
public class FlashcardManager {

    // --- Fields: ตัวแปรที่ใช้ภายในคลาส ---

    private final Stage primaryStage; // หน้าต่างหลักของแอปพลิเคชัน (JavaFX Stage) เพื่อใช้เปลี่ยน Scene
    private final VocabularyRepository vocabRepo; // แหล่งข้อมูลสำหรับดึงคำศัพท์จากฐานข้อมูล
    private final Runnable onExit; // Callback หรือฟังก์ชันที่จะถูกเรียกเมื่อผู้ใช้ต้องการออกจากหน้านี้

    private final String level; // ระดับความยากของคำศัพท์ที่กำลังเรียน (เช่น "N5", "N4")
    private final int roundSize; // จำนวนคำศัพท์ที่จะเรียนในแต่ละรอบ
    private final List<Vocabulary> allWordsForLevel; // รายการคำศัพท์ทั้งหมดสำหรับระดับนี้ ดึงมาจากฐานข้อมูล
    private final List<Vocabulary> learnedWords = new ArrayList<>(); // รายการคำศัพท์ที่ผู้ใช้ตอบถูกใน Quiz แล้ว
    private List<Vocabulary> currentRoundWords; // รายการคำศัพท์สำหรับรอบปัจจุบัน (ทั้งใน Flashcard และ Quiz)

    /**
     * Constructor: เมธอดพิเศษที่จะถูกเรียกเมื่อมีการสร้าง Object ของ FlashcardManager
     * @param primaryStage หน้าต่างหลักของแอปพลิเคชัน
     * @param vocabRepo Repository สำหรับจัดการข้อมูลคำศัพท์
     * @param level ระดับที่เลือก
     * @param roundSize จำนวนคำต่อรอบ
     * @param onExit ฟังก์ชันที่จะทำงานเมื่อจบกระบวนการ (เช่น กลับไปหน้าเลือกด่าน)
     */
    public FlashcardManager(Stage primaryStage, VocabularyRepository vocabRepo, String level, int roundSize, Runnable onExit) {
        this.primaryStage = primaryStage;
        this.vocabRepo = vocabRepo;
        this.level = level;
        this.roundSize = roundSize;
        this.onExit = onExit;
        // ดึงคำศัพท์ทั้งหมดสำหรับระดับที่ระบุมาจากฐานข้อมูล และเก็บไว้ใน List
        this.allWordsForLevel = vocabRepo.findByLevel(level);
    }

    /**
     * เมธอดเริ่มต้นกระบวนการเรียนรู้
     * โดยจะเริ่มจากการดึงคำศัพท์ชุดแรกสำหรับรอบที่ 1
     */
    public void start() {
        fetchNextRound();
    }

    /**
     * ดึงคำศัพท์สำหรับรอบถัดไป
     * โดยจะคัดกรองเฉพาะคำที่ "ยังไม่เคยเรียน" (ไม่มีอยู่ใน learnedWords)
     */
    private void fetchNextRound() {
        // 1. กรองหาคำศัพท์ที่ยังไม่ได้เรียน (unseenWords)
        List<Vocabulary> unseenWords = allWordsForLevel.stream()
                .filter(word -> !learnedWords.contains(word)) // เงื่อนไข: คำศัพท์ต้องไม่อยู่ใน List learnedWords
                .collect(Collectors.toList());

        // 2. ตรวจสอบว่ายังมีคำศัพท์ที่ยังไม่ได้เรียนเหลืออยู่หรือไม่
        if (unseenWords.isEmpty()) {
            // ถ้าไม่เหลือแล้ว (เรียนครบทุกคำแล้ว) ให้แสดงหน้าจอแสดงความยินดี
            showCongratulationsScreen();
            return; // จบการทำงานของเมธอดนี้
        }

        // 3. สับเปลี่ยนลำดับคำศัพท์ที่ยังไม่ได้เรียนเพื่อการสุ่ม
        Collections.shuffle(unseenWords);
        // 4. เลือกคำศัพท์มาตามจำนวน roundSize ที่กำหนด และเก็บไว้ใน currentRoundWords
        this.currentRoundWords = unseenWords.stream().limit(roundSize).collect(Collectors.toList());
        // 5. แสดงหน้าจอ Flashcard พร้อมกับคำศัพท์ชุดปัจจุบัน
        showFlashcardScreen();
    }

    /**
     * สร้างและแสดงหน้าจอ Flashcard (View)
     */
    private void showFlashcardScreen() {
        // สร้าง Object ของ FlashcardScreen โดยส่งคำศัพท์รอบปัจจุบัน และฟังก์ชันที่จะทำเมื่อดู Flashcard จบ (คือ showQuizScreen)
        FlashcardScreen flashcardScreen = new FlashcardScreen(currentRoundWords, this::showQuizScreen);
        // นำ Scene ที่ได้จาก flashcardScreen มาแสดงบนหน้าต่างหลัก
        primaryStage.setScene(flashcardScreen.getScene());
    }

    /**
     * สร้างและแสดงหน้าจอ Quiz (View) โดยมีการแยก Controller และ View ออกจากกัน
     * ตามหลักการ MVC (Model-View-Controller)
     */
    private void showQuizScreen() {
        // 1. สร้าง QuizController ก่อน และส่งข้อมูลที่จำเป็นเข้าไป
        QuizController quizController = new QuizController(
                currentRoundWords,    // คำศัพท์ที่จะใช้ใน Quiz รอบนี้
                allWordsForLevel,     // คำศัพท์ทั้งหมดในระดับนี้ (เพื่อใช้สร้างตัวเลือกผิด)
                (isSuccess) -> {      // Lambda Expression นี้คือ Callback 'onQuizFinished' ที่จะถูกเรียกเมื่อทำ Quiz เสร็จ
                    if (isSuccess) {
                        // ถ้าทำ Quiz ผ่าน (ตอบถูกหมด)
                        learnedWords.addAll(currentRoundWords); // เพิ่มคำศัพท์ชุดนี้ไปยัง List คำที่เรียนแล้ว
                        fetchNextRound();                       // ไปยังรอบถัดไป
                    } else {
                        // ถ้าทำ Quiz ไม่ผ่าน
                        showFlashcardScreen(); // กลับไปทบทวน Flashcard ชุดเดิมอีกครั้ง
                    }
                }
        );

        // 2. สร้าง QuizScreen (View) และส่ง Controller ที่เพิ่งสร้างเข้าไป
        QuizScreen quizScreen = new QuizScreen(quizController);

        // 3. นำ Scene ที่ได้จาก quizScreen (View) มาแสดงผล
        primaryStage.setScene(quizScreen.getScene());
    }

    /**
     * สร้างและแสดงหน้าจอแสดงความยินดี (เมื่อเรียนครบทุกคำในระดับ)
     */
    private void showCongratulationsScreen() {
        CongratulationsScreen congratsScreen = new CongratulationsScreen(
                this::startFinalExam, // ส่งฟังก์ชันสำหรับเริ่มทำ Final Exam
                onExit                // ส่งฟังก์ชันสำหรับกลับไปยังหน้าหลัก
        );
        primaryStage.setScene(congratsScreen.getScene());
    }

    /**
     * เมธอดสำหรับเริ่มทำ Final Exam (ปัจจุบันยังเป็นแค่ตัวอย่าง)
     */
    private void startFinalExam() {
        // ในอนาคต ส่วนนี้จะถูกพัฒนาเพื่อเริ่มการทดสอบ Final Exam
        System.out.println("Starting Final Exam for level " + level);
    }
}