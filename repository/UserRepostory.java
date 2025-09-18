package repository;

import Main.User;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

/**
 * คลาสนี้ทำหน้าที่จัดการการเชื่อมต่อและคำสั่งทั้งหมดที่เกี่ยวกับตาราง 'users' ในฐานข้อมูล
 */
public class UserRepostory {


    private static final String DATABASE_URL = "jdbc:sqlite:Vocab.db";

    /**
     * Constructor ของ UserRepository
     * เมื่อถูกสร้างขึ้น จะทำการตรวจสอบและเตรียมตารางให้พร้อมใช้งานทันที
     */
    public UserRepostory() {
        initializeTable();
    }

    /**
     * ค้นหาผู้ใช้ด้วย username จากฐานข้อมูล
     * @param username ชื่อผู้ใช้ที่ต้องการค้นหา
     * @return Optional ที่อาจจะมี User object หรือเป็นค่าว่างถ้าหาไม่เจอ
     */
    public Optional<User> findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";

        try (Connection conn = DriverManager.getConnection(DATABASE_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                User user = new User(
                        rs.getInt("user_id"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("email"),
                        rs.getTimestamp("create_time"),
                        rs.getInt("is_active") == 1
                );
                return Optional.of(user);
            }
        } catch (SQLException e) {
            System.err.println("Error finding user by username: " + e.getMessage());
        }
        return Optional.empty();
    }

    /**
     * บันทึกข้อมูลผู้ใช้ใหม่ลงฐานข้อมูล
     * @param username ชื่อผู้ใช้
     * @param password รหัสผ่าน (ควรเป็นค่าที่ถูก Hash แล้ว)
     * @param email อีเมล
     * @throws SQLException หากการบันทึกล้มเหลว
     */
    public void save(String username, String password, String email) throws SQLException {
        String sql = "INSERT INTO users(username, password, email) VALUES(?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(DATABASE_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.setString(3, email);
            pstmt.executeUpdate();
            System.out.println("User '" + username + "' was saved to the database successfully.");

        } catch (SQLException e) {
            System.err.println("Error saving user: " + e.getMessage());
            throw e;
        }
    }

    /**
     * เตรียมฐานข้อมูล: สร้างตาราง users ถ้ายังไม่มีอยู่
     * พร้อมเพิ่มข้อมูลตัวอย่าง 1 user สำหรับการทดสอบครั้งแรก
     */
    private void initializeTable() {
        String sqlCreateTable = "CREATE TABLE IF NOT EXISTS users ("
                + " user_id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + " username TEXT NOT NULL UNIQUE,"
                + " email TEXT NOT NULL UNIQUE,"
                + " password TEXT NOT NULL,"
                + " create_time DATETIME DEFAULT CURRENT_TIMESTAMP,"
                + " is_active INTEGER DEFAULT 1"
                + ");";

        try (Connection conn = DriverManager.getConnection(DATABASE_URL);
             Statement stmt = conn.createStatement()) {
            stmt.execute(sqlCreateTable);
        } catch (SQLException e) {
            System.err.println("Error initializing table: " + e.getMessage());
        }
    }
}