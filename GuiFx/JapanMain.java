package GuiFx;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * JapanMain สร้างหน้าจอเมนูหลักของแอปพลิเคชัน
 * ประกอบด้วยตัวเลือกหลักๆ สำหรับการเรียนรู้
 */
public class JapanMain {

    // --- Fields: UI Components ---
    // ตัวแปรสำหรับเก็บกล่องเมนูแต่ละอัน เพื่อให้คลาสอื่นสามารถเข้าถึงและกำหนด Event (เช่น setOnMouseClicked) ได้
    private HBox vocabBox;
    private HBox grammarBox;
    private HBox chatBox;

    /**
     * สร้างและคืนค่า Scene ของหน้าเมนูหลัก
     * @return Scene ที่พร้อมจะนำไปแสดงบน Stage
     */
    public Scene createScene() {
        // --- Layout หลัก ---
        VBox root = new VBox(30); // VBox เป็น Layout ที่จัดเรียง Component แนวตั้ง, เว้นระยะห่างระหว่าง Component 30px
        root.setAlignment(Pos.TOP_CENTER); // จัดให้ทุกอย่างอยู่กึ่งกลางแนวนอน และชิดบน
        root.setPadding(new Insets(50, 20, 50, 20)); // เว้นขอบ (บน, ขวา, ล่าง, ซ้าย)
        root.setStyle("-fx-background-color: #F4F5F7;"); // กำหนดสีพื้นหลัง

        // --- ส่วนหัวเรื่อง ---
        Label mainTitle = new Label("เรียนภาษาญี่ปุ่น");
        mainTitle.setFont(Font.font("System", FontWeight.BOLD, 36)); // กำหนดฟอนต์, ขนาด, และความหนา
        mainTitle.setTextFill(Color.web("#6E4DFF")); // กำหนดสีตัวอักษร

        Label subTitle = new Label("เลือกโหมดที่ต้องการเรียนรู้");
        subTitle.setFont(Font.font("System", 18));
        subTitle.setTextFill(Color.web("#6B7280"));

        // --- Container สำหรับกล่องตัวเลือก ---
        VBox optionsContainer = new VBox(20);
        optionsContainer.setAlignment(Pos.CENTER);
        optionsContainer.setMaxWidth(450); // จำกัดความกว้างสูงสุดเพื่อให้ดูสวยงามบนหน้าจอขนาดใหญ่

        // --- สร้างกล่องตัวเลือกโดยเรียกใช้เมธอด createOptionBox ---
        // และเก็บผลลัพธ์ไว้ในตัวแปรของคลาส
        vocabBox = createOptionBox("file:icon/vocabulary.png", "เรียนคำศัพท์", "ทบทวนคำศัพท์ด้วย Flashcard");
        grammarBox = createOptionBox("file:icon/grammar.png", "เรียนไวยากรณ์", "ศึกษาหัวข้อไวยากรณ์ตามระดับ");
        chatBox = createOptionBox("file:icon/chat.png", "สนทนากับ AI", "ฝึกคุยตามสถานการณ์ที่กำหนดเอง");

        // เพิ่มกล่องตัวเลือกทั้งหมดลงใน optionsContainer
        optionsContainer.getChildren().addAll(vocabBox, grammarBox, chatBox);


        root.getChildren().addAll(mainTitle, subTitle, optionsContainer);
        // สร้าง Scene จาก Layout ที่เสร็จสมบูรณ์แล้ว
        return new Scene(root, 600, 700);
    }

    /**
     * เมธอดสำหรับสร้างกล่องตัวเลือก (HBox) ที่มีสไตล์เหมือนกัน
     * ประกอบด้วย ไอคอน, หัวข้อ, และคำอธิบายย่อย
     * @param iconPath ที่อยู่ของไฟล์ไอคอน
     * @param title หัวข้อหลัก
     * @param subtitle คำอธิบายย่อย
     * @return HBox ที่เป็นกล่องตัวเลือกพร้อมสไตล์
     */
    private HBox createOptionBox(String iconPath, String title, String subtitle) {
        // --- ส่วนไอคอน ---
        ImageView iconView = new ImageView();
        try {
            // โหลดรูปภาพจาก path ที่ระบุ, กำหนดขนาด, และตั้งค่าให้ภาพคมชัด
            Image icon = new Image(iconPath, 40, 40, true, true);
            iconView.setImage(icon);
        } catch (Exception e) {
            System.err.println("Warning: Cannot load image: " + iconPath);
        }

        VBox iconContainer = new VBox(iconView);
        iconContainer.setAlignment(Pos.CENTER);
        iconContainer.setPadding(new Insets(15));

        // กำหนดสีพื้นหลังของไอคอนตามหัวข้อ
        String iconBgColor = "#E9E5FF"; // สีม่วงอ่อน (ค่าเริ่มต้น)
        if (title.contains("ไวยากรณ์")) iconBgColor = "#D9FBE6"; // สีเขียวอ่อน
        else if (title.contains("AI")) iconBgColor = "#FFF4D2"; // สีเหลืองอ่อน
        iconContainer.setStyle("-fx-background-color: " + iconBgColor + "; -fx-background-radius: 10;");

        // --- ส่วนข้อความ ---
        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 18));
        titleLabel.setTextFill(Color.web("#1F2937"));

        Label subtitleLabel = new Label(subtitle);
        subtitleLabel.setFont(Font.font("System", 14));
        subtitleLabel.setTextFill(Color.web("#6B7280"));

        VBox textContainer = new VBox(5, titleLabel, subtitleLabel);
        textContainer.setAlignment(Pos.CENTER_LEFT);

        // --- รวมไอคอนและข้อความเข้าด้วยกัน ---
        HBox optionBox = new HBox(20, iconContainer, textContainer); // HBox จัดเรียงแนวนอน
        optionBox.setAlignment(Pos.CENTER_LEFT);
        optionBox.setPadding(new Insets(15));

        // --- กำหนดสไตล์และ Hover Effect ---
        String baseStyle = "-fx-background-color: white; -fx-background-radius: 15; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 10, 0, 0, 5);";
        String hoverStyle = "-fx-background-color: white; -fx-background-radius: 15; -fx-cursor: hand; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 5);";
        optionBox.setStyle(baseStyle);

        // เมื่อเมาส์ชี้เข้ามา ให้ใช้ hoverStyle
        optionBox.setOnMouseEntered(e -> optionBox.setStyle(hoverStyle));
        // เมื่อเมาส์ออก ให้กลับไปใช้ baseStyle
        optionBox.setOnMouseExited(e -> optionBox.setStyle(baseStyle));

        HBox.setHgrow(textContainer, Priority.ALWAYS); // ทำให้ส่วนข้อความขยายเต็มพื้นที่ที่เหลือ
        return optionBox;
    }

    // --- Getters ---
    // เมธอดเหล่านี้ทำให้คลาสอื่น (เช่น Application หลัก) สามารถเข้าถึงกล่องเมนู
    // เพื่อกำหนดว่าจะให้ทำอะไรเมื่อถูกคลิก
    public HBox getVocabBox() {
        return vocabBox;
    }

    public HBox getGrammarBox() {
        return grammarBox;
    }

    public HBox getChatBox() {
        return chatBox;
    }
}