package GuiFx;

import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import javafx.util.Duration;

import java.util.Arrays;
import java.util.List;
import java.util.function.BiConsumer;

/**
 * LevelSelectionScreen สร้าง UI สำหรับหน้าเลือกระดับ (N5-N1)
 * และกำหนดจำนวนคำศัพท์ที่จะเรียนในแต่ละรอบ
 */
public class LevelSelectionScreen {

    // --- Fields ---
    private final Scene scene;
    private final VBox roundsPanel; // Panel ที่เลื่อนขึ้นลงได้ สำหรับเลือกจำนวนคำ
    private final TranslateTransition slideUp; // Animation เลื่อนขึ้น
    private final TranslateTransition slideDown; // Animation เลื่อนลง
    private String selectedLevel = "N5"; // เก็บระดับที่ถูกเลือก, ค่าเริ่มต้น N5

    /**
     * Constructor
     * @param onBackClicked       Callback (Runnable) ที่จะทำงานเมื่อกดย้อนกลับ
     * @param onStartFlashcards   Callback (BiConsumer) ที่จะทำงานเมื่อกดเริ่ม
     * (ส่งค่า String:ระดับ และ Integer:จำนวนคำ กลับไป)
     */
    public LevelSelectionScreen(Runnable onBackClicked, BiConsumer<String, Integer> onStartFlashcards) {
        // StackPane ใช้สำหรับวาง Layout ซ้อนกัน (วาง mainLayout และ roundsPanel ซ้อนกัน)
        StackPane rootStackPane = new StackPane();
        rootStackPane.getStyleClass().add("root");

        // --- Layout หลัก (ส่วนบน) ---
        VBox mainLayout = new VBox(20);
        mainLayout.setAlignment(Pos.TOP_CENTER);
        mainLayout.setPadding(new Insets(20));

        // --- ปุ่มย้อนกลับ (ใช้ SVG สำหรับลูกศร) ---
        Button backButton = new Button();
        SVGPath arrow = new SVGPath();
        arrow.setContent("M15.75 19.5L8.25 12l7.5-7.5");
        arrow.setStyle("-fx-stroke: #4B5563; -fx-stroke-width: 2;");
        backButton.setGraphic(arrow);
        backButton.getStyleClass().add("back-button");
        backButton.setOnAction(e -> onBackClicked.run());
        HBox headerBox = new HBox(backButton);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        headerBox.setPadding(new Insets(0, 0, 20, 0));

        // --- หัวเรื่อง ---
        Label title = new Label("เลือกระดับคำศัพท์");
        title.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: #4B5563;");

        // --- ปุ่มเลือกระดับ (N5-N1) ---
        FlowPane buttonPane = new FlowPane(15, 15); // FlowPane จะจัดปุ่มขึ้นบรรทัดใหม่ให้อัตโนมัติ
        buttonPane.setAlignment(Pos.CENTER);
        buttonPane.setMaxWidth(350);

        List<String> levels = Arrays.asList("N5", "N4", "N3", "N2", "N1");
        for (String level : levels) {
            Button levelButton = new Button(level);
            levelButton.getStyleClass().add("level-button");
            levelButton.setPrefSize(160, 60);
            buttonPane.getChildren().add(levelButton);
        }

        mainLayout.getChildren().addAll(headerBox, title, buttonPane);

        // --- สร้าง Panel, Animation, และกำหนดการทำงาน ---
        Slider roundsSlider = new Slider(5, 50, 10); // Slider (min, max, default)
        this.roundsPanel = createRoundsPanel(roundsSlider, onStartFlashcards);
        StackPane.setAlignment(roundsPanel, Pos.BOTTOM_CENTER); // จัด panel ให้อยู่ด้านล่างของ StackPane
        roundsPanel.setTranslateY(300); // ซ่อน Panel ไว้ด้านล่างก่อน

        this.slideUp = createSlideTransition(roundsPanel, 300, 0); // สร้าง animation จาก Y=300 ไป Y=0
        this.slideDown = createSlideTransition(roundsPanel, 0, 300); // สร้าง animation จาก Y=0 ไป Y=300

        // --- ทำให้ปุ่มระดับแสดง Panel ---
        buttonPane.getChildren().forEach(node -> {
            Button levelButton = (Button) node;
            levelButton.setOnAction(e -> {
                // ล้าง class 'selected' ออกจากปุ่มอื่นทั้งหมด
                buttonPane.getChildren().forEach(n -> n.getStyleClass().remove("selected"));
                // เพิ่ม class 'selected' ให้ปุ่มที่ถูกกด
                levelButton.getStyleClass().add("selected");
                this.selectedLevel = levelButton.getText(); // อัปเดตระดับที่เลือก
                slideUp.play(); // เล่น animation เลื่อนขึ้น
            });
        });

        // กำหนดให้ปุ่มแรก (N5) ถูกเลือกเป็นค่าเริ่มต้น
        if (!buttonPane.getChildren().isEmpty()) {
            buttonPane.getChildren().get(0).getStyleClass().add("selected");
        }

        rootStackPane.getChildren().addAll(mainLayout, roundsPanel);

        this.scene = new Scene(rootStackPane, 600, 700);
        loadStylesheet();
    }

    /**
     * สร้าง VBox ที่เป็น Panel สำหรับเลือกจำนวนคำ
     * @param roundsSlider Slider ที่จะใช้
     * @param onStartFlashcards Callback ที่จะทำงานเมื่อกดปุ่ม "เริ่ม"
     * @return VBox ที่เป็น Panel
     */
    private VBox createRoundsPanel(Slider roundsSlider, BiConsumer<String, Integer> onStartFlashcards) {
        VBox panel = new VBox(15);
        panel.getStyleClass().add("rounds-panel");
        panel.setAlignment(Pos.CENTER);
        panel.setPadding(new Insets(20, 30, 20, 30));
        panel.setMaxHeight(250);
        panel.setMaxWidth(450);

        Label panelTitle = new Label("จำครั้งละกี่คำ?");
        panelTitle.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        Label sliderValueLabel = new Label("10 คำ");
        sliderValueLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #6366f1;");

        // ตั้งค่า Slider
        roundsSlider.setBlockIncrement(5);
        roundsSlider.setShowTickLabels(true);
        roundsSlider.setShowTickMarks(true);
        roundsSlider.setMajorTickUnit(15);

        // Listener: เมื่อค่าของ slider เปลี่ยน, ให้อัปเดตข้อความใน sliderValueLabel
        roundsSlider.valueProperty().addListener((obs, oldVal, newVal) ->
                sliderValueLabel.setText(String.format("%.0f คำ", newVal))
        );

        Button startButton = new Button("เริ่ม");
        startButton.getStyleClass().add("start-button");
        Button cancelButton = new Button("ยกเลิก");
        cancelButton.getStyleClass().add("cancel-button");

        HBox buttonBox = new HBox(20, cancelButton, startButton);
        buttonBox.setAlignment(Pos.CENTER);

        // กำหนด Action ให้ปุ่ม
        cancelButton.setOnAction(e -> slideDown.play()); // กด "ยกเลิก" -> Panel เลื่อนลง
        startButton.setOnAction(e -> {
            slideDown.play(); // กด "เริ่ม" -> Panel เลื่อนลง
            // เมื่อ Animation เลื่อนลงจบ (setOnFinished) ให้เรียกใช้ Callback onStartFlashcards
            slideDown.setOnFinished(event -> {
                int rounds = (int) roundsSlider.getValue(); // ดึงค่าจาก slider
                onStartFlashcards.accept(this.selectedLevel, rounds); // ส่งค่าระดับและจำนวนคำกลับไป
            });
        });

        panel.getChildren().addAll(panelTitle, sliderValueLabel, roundsSlider, buttonBox);
        return panel;
    }

    /**
     * Helper method สำหรับสร้าง Animation การเลื่อน (TranslateTransition)
     * @param node Node ที่จะให้เคลื่อนที่
     * @param fromY ตำแหน่ง Y เริ่มต้น
     * @param toY ตำแหน่ง Y สิ้นสุด
     * @return TranslateTransition object
     */
    private TranslateTransition createSlideTransition(VBox node, double fromY, double toY) {
        TranslateTransition transition = new TranslateTransition(Duration.millis(400), node);
        transition.setFromY(fromY);
        transition.setToY(toY);
        return transition;
    }

    /**
     * โหลดไฟล์ CSS
     */
    private void loadStylesheet() {
        try {
            String cssPath = getClass().getResource("advanced-login-styles.css").toExternalForm();
            this.scene.getStylesheets().add(cssPath);
        } catch (Exception e) {
            System.err.println("CRITICAL ERROR: Cannot find CSS file 'advanced-login-styles.css'");
        }
    }

    /**
     * คืนค่า Scene
     */
    public Scene getScene() {
        return scene;
    }
}