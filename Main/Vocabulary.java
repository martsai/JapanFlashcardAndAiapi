package Main;

/**
 * คลาส Vocabulary เป็น Model สำหรับจัดเก็บข้อมูลของคำศัพท์แต่ละคำ
 * มีโครงสร้างตรงกับตาราง 'vocabulary' ในฐานข้อมูล
 */
public class Vocabulary {
    // --- Fields: คุณสมบัติของคำศัพท์ ---
    private final int id;               // ID ของคำศัพท์ (Primary Key)
    private final String jlptLevel;     // ระดับ JLPT ของคำศัพท์ (เช่น N5, N4)
    private final String kanji;         // ตัวอักษรคันจิ (อาจเป็นค่าว่างได้)
    private final String hiragana;      // ตัวอักษรฮิรางานะ (เสียงอ่าน)
    private final String romaji;        // ตัวอักษรโรมันจิ (เสียงอ่าน)
    private final String translation;   // คำแปล (ในที่นี้คือภาษาไทย)

    /**
     * Constructor สำหรับสร้าง Object ของ Vocabulary พร้อมกำหนดค่าทั้งหมด
     * @param id ID
     * @param jlptLevel ระดับ JLPT
     * @param kanji คันจิ
     * @param hiragana ฮิรางานะ
     * @param romaji โรมันจิ
     * @param translation คำแปล
     */
    public Vocabulary(int id, String jlptLevel, String kanji, String hiragana, String romaji, String translation) {
        this.id = id;
        this.jlptLevel = jlptLevel;
        this.kanji = kanji;
        this.hiragana = hiragana;
        this.romaji = romaji;
        this.translation = translation;
    }

    // --- Getters ---
    // เมธอดสำหรับให้คลาสอื่นสามารถอ่านค่าของคุณสมบัติต่างๆ ได้
    public String getJlptLevel() { return jlptLevel; }
    public String getKanji() { return kanji; }
    public String getHiragana() { return hiragana; }
    public String getRomaji() { return romaji; }
    public String getTranslation() { return translation; }
}