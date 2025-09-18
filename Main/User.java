package Main;
import java.sql.Timestamp;

/**
 * คลาส User เป็น Model สำหรับจัดเก็บข้อมูลของผู้ใช้
 * โดยแต่ละ Object ของคลาสนี้จะแทนผู้ใช้หนึ่งคนในระบบ
 * มีโครงสร้างตรงกับตาราง 'users' ในฐานข้อมูล
 */
public class User {
    // --- Fields: คุณสมบัติของ User ---
    private int id;                 // ID ของผู้ใช้ (Primary Key)
    private String username;        // ชื่อผู้ใช้สำหรับเข้าระบบ
    private String password;        // รหัสผ่าน (ที่ถูกเข้ารหัสแล้ว)
    private String email;           // อีเมลของผู้ใช้
    private Timestamp createTime;   // วันเวลาที่สมัครสมาชิก
    private boolean isActive;       // สถานะของบัญชี (true = ใช้งานได้, false = ถูกระงับ)

    /**
     * Constructor สำหรับสร้าง Object ของ User พร้อมกับกำหนดค่าทั้งหมด
     * มักจะถูกเรียกใช้เมื่อดึงข้อมูลจากฐานข้อมูลมาสร้างเป็น Object
     * @param id ID จากฐานข้อมูล
     * @param username ชื่อผู้ใช้
     * @param password รหัสผ่านที่เข้ารหัสแล้ว
     * @param email อีเมล
     * @param createTime วันเวลาที่สร้างบัญชี
     * @param isActive สถานะบัญชี
     */
    public User(int id, String username, String password, String email, Timestamp createTime, boolean isActive) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.email = email;
        this.createTime = createTime;
        this.isActive = isActive;
    }

    // --- Getters ---
    // เมธอดสำหรับให้คลาสอื่นสามารถ "อ่าน" ค่าของคุณสมบัติต่างๆ ได้
    // แต่ไม่สามารถแก้ไขได้โดยตรง (Encapsulation)
    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getEmail() { return email; }
    public Timestamp getCreateTime() { return createTime; }
    public boolean isActive() { return isActive; }
}