package controller;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.GridPane;
import javafx.util.Duration;
import Main.Vocabulary;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

/**
 * QuizController จัดการตรรกะทั้งหมดที่เกิดขึ้นในหน้า Quiz
 * ตั้งแต่การแสดงคำถาม, ตรวจคำตอบ, จนถึงการสรุปผล
 */
public class QuizController {

    // --- Fields: ตัวแปรที่ใช้ภายในคลาส ---

    private int currentQuestionIndex = 0; // ดัชนีของคำถามปัจจุบันที่กำลังแสดงอยู่ (เริ่มจาก 0)
    private int correctAnswers = 0; // จำนวนคำตอบที่ถูกต้อง
    private final List<Vocabulary> quizWords; // รายการคำศัพท์ที่จะใช้เป็นคำถามใน Quiz รอบนี้
    private final List<Vocabulary> allWordsForLevel; // รายการคำศัพท์ทั้งหมดในระดับนี้ (สำหรับสร้างตัวเลือกผิด)
    private final Consumer<Boolean> onQuizFinished; // Callback ที่จะถูกเรียกเมื่อ Quiz จบ, ส่งค่า true ถ้าผ่าน, false ถ้าไม่ผ่าน

    // --- UI Components: ตัวแปรสำหรับอ้างอิงถึงส่วนแสดงผลจาก View ---
    private Label progressTextLabel;
    private ProgressBar progressBar;
    private Label questionLabel;
    private GridPane optionsGrid;

    /**
     * Constructor: ตั้งค่า QuizController
     * @param quizWords คำศัพท์สำหรับรอบ Quiz นี้
     * @param allWordsForLevel คำศัพท์ทั้งหมดในระดับ (เพื่อสร้างตัวเลือก)
     * @param onQuizFinished Callback ที่จะทำงานเมื่อ Quiz จบ
     */
    public QuizController(List<Vocabulary> quizWords, List<Vocabulary> allWordsForLevel, Consumer<Boolean> onQuizFinished) {
        this.quizWords = new ArrayList<>(quizWords); // สร้าง List ใหม่เพื่อป้องกันการแก้ไขจากภายนอก
        Collections.shuffle(this.quizWords); // สับเปลี่ยนลำดับคำถามเพื่อไม่ให้ซ้ำเดิมทุกรอบ
        this.allWordsForLevel = allWordsForLevel;
        this.onQuizFinished = onQuizFinished;
    }

    /**
     * รับ UI Components จาก View และเริ่มการทำงานของ Quiz
     * @param progressTextLabel Label แสดงความคืบหน้า (เช่น "คำถามที่ 1 / 5")
     * @param progressBar แถบแสดงความคืบหน้า
     * @param questionLabel Label แสดงคำถาม (เช่น คันจิ หรือ ฮิรางานะ)
     * @param optionsGrid พื้นที่สำหรับวางปุ่มตัวเลือก
     */
    public void initialize(Label progressTextLabel, ProgressBar progressBar, Label questionLabel, GridPane optionsGrid) {
        this.progressTextLabel = progressTextLabel;
        this.progressBar = progressBar;
        this.questionLabel = questionLabel;
        this.optionsGrid = optionsGrid;
        displayNextQuestion(); // เริ่มแสดงคำถามข้อแรก
    }

    /**
     * แสดงคำถามและตัวเลือกข้อถัดไป
     */
    private void displayNextQuestion() {
        // ตรวจสอบว่าทำครบทุกข้อแล้วหรือยัง
        if (currentQuestionIndex >= quizWords.size()) {
            finishQuiz(); // ถ้าครบแล้ว ให้ไปที่เมธอดสรุปผล
            return;
        }

        optionsGrid.setDisable(false); // เปิดให้ปุ่มตัวเลือกสามารถกดได้
        updateProgress(); // อัปเดตแถบความคืบหน้าและข้อความ

        Vocabulary currentWord = quizWords.get(currentQuestionIndex); // ดึงคำศัพท์สำหรับคำถามปัจจุบัน
        // กำหนดคำถาม: ถ้ามีคันจิให้ใช้คันจิ, ถ้าไม่มีให้ใช้ฮิรางานะ
        String questionText = (currentWord.getKanji() != null && !currentWord.getKanji().isEmpty()) ? currentWord.getKanji() : currentWord.getHiragana();
        questionLabel.setText(questionText); // แสดงคำถามบนหน้าจอ

        List<String> options = generateOptions(currentWord); // สร้างตัวเลือก (1 ถูก, 3 ผิด)
        optionsGrid.getChildren().clear(); // ล้างปุ่มตัวเลือกเก่าออกก่อน

        // วนลูปสร้างปุ่มตัวเลือก 4 ปุ่ม
        for (int i = 0; i < options.size(); i++) {
            Button optionButton = new Button(options.get(i));
            optionButton.getStyleClass().add("level-button"); // กำหนด CSS class
            optionButton.setPrefSize(250, 70); // กำหนดขนาด
            String answer = options.get(i);
            // กำหนด Action เมื่อปุ่มถูกกด: ให้เรียกเมธอด checkAnswer พร้อมส่งคำตอบที่เลือกและคำตอบที่ถูกไป
            optionButton.setOnAction(e -> checkAnswer(answer, currentWord.getTranslation()));
            optionsGrid.add(optionButton, i % 2, i / 2); // เพิ่มปุ่มลงใน GridPane แบบ 2x2
        }
    }

    /**
     * ตรวจสอบคำตอบที่ผู้ใช้เลือก
     * @param selectedAnswer คำแปลที่ผู้ใช้เลือก
     * @param correctAnswer คำแปลที่ถูกต้องของคำศัพท์
     */
    private void checkAnswer(String selectedAnswer, String correctAnswer) {
        optionsGrid.setDisable(true); // ปิดไม่ให้กดปุ่มตัวเลือกซ้ำ
        if (selectedAnswer.equals(correctAnswer)) {
            correctAnswers++; // ถ้าตอบถูก, เพิ่มคะแนน
        }

        // วนลูปผ่านปุ่มทุกปุ่มเพื่อเปลี่ยนสีตามผลลัพธ์
        for (javafx.scene.Node node : optionsGrid.getChildren()) {
            Button button = (Button) node;
            if (button.getText().equals(correctAnswer)) {
                // ถ้าเป็นปุ่มของคำตอบที่ถูก -> เปลี่ยนเป็นสีเขียว
                button.getStyleClass().add("quiz-option-button-correct");
            } else if (button.getText().equals(selectedAnswer)) {
                // ถ้าเป็นปุ่มที่ผู้ใช้เลือก "แต่ผิด" -> เปลี่ยนเป็นสีแดง
                button.getStyleClass().add("quiz-option-button-incorrect");
            }
        }

        currentQuestionIndex++; // เลื่อนไปยังคำถามข้อถัดไป
        // หน่วงเวลา 1.5 วินาที ก่อนที่จะแสดงคำถามข้อถัดไป เพื่อให้ผู้ใช้เห็นผลลัพธ์ก่อน
        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(1.5), e -> displayNextQuestion()));
        timeline.play();
    }

    /**
     * อัปเดต UI ที่เกี่ยวกับความคืบหน้า
     */
    private void updateProgress() {
        int displayIndex = Math.min(currentQuestionIndex + 1, quizWords.size()); // เลขข้อที่กำลังจะแสดง
        progressTextLabel.setText(String.format("คำถามที่ %d / %d", displayIndex, quizWords.size()));
        progressBar.setProgress((double) displayIndex / quizWords.size()); // คำนวณ % ความคืบหน้า
    }

    /**
     * สร้างรายการตัวเลือกสำหรับคำถามปัจจุบัน
     * @param correctWord คำศัพท์ที่เป็นคำตอบที่ถูกต้อง
     * @return รายการ String ของตัวเลือก 4 ข้อ (1 ถูก, 3 ผิด) ที่สลับลำดับแล้ว
     */
    private List<String> generateOptions(Vocabulary correctWord) {
        List<String> options = new ArrayList<>();
        options.add(correctWord.getTranslation()); // 1. เพิ่มคำตอบที่ถูกลงไปก่อน

        // 2. เตรียม Pool ของตัวเลือกที่ผิด
        List<Vocabulary> wrongOptionsPool = new ArrayList<>(allWordsForLevel);
        wrongOptionsPool.remove(correctWord); // ลบคำตอบที่ถูกออกจาก Pool
        Collections.shuffle(wrongOptionsPool); // สุ่มลำดับ Pool

        // 3. ดึงตัวเลือกผิดมา 3 ข้อจาก Pool
        for (int i = 0; i < 3 && i < wrongOptionsPool.size(); i++) {
            options.add(wrongOptionsPool.get(i).getTranslation());
        }

        Collections.shuffle(options); // 4. สลับลำดับตัวเลือกทั้งหมดเพื่อให้ตำแหน่งคำตอบที่ถูกเป็นแบบสุ่ม
        return options;
    }

    /**
     * สรุปผล Quiz และแจ้งให้ผู้ใช้ทราบ
     */
    private void finishQuiz() {
        // ใช้ Platform.runLater เพื่อให้แน่ใจว่าการแก้ไข UI (เช่นการแสดง Alert) จะทำงานบน JavaFX Application Thread
        Platform.runLater(() -> {
            // เงื่อนไขการผ่าน: ต้องตอบถูกทุกข้อ
            boolean isSuccess = (correctAnswers == quizWords.size());
            String message = String.format("คุณทำได้ %d / %d คะแนน\n%s",
                    correctAnswers, quizWords.size(),
                    isSuccess ? "ยอดเยี่ยม! ไปยังชุดต่อไปกันเลย" : "พยายามอีกครั้งนะ!");

            // สร้างและแสดง Alert บอกผลคะแนน
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("ผลการทดสอบ");
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();

            // เรียก Callback 'onQuizFinished' พร้อมส่งผลลัพธ์ (true/false) กลับไปให้ FlashcardManager
            onQuizFinished.accept(isSuccess);
        });
    }
}