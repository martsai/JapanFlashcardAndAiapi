package repository;

import Main.Vocabulary;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class VocabularyRepository {
    private static final String DATABASE_URL = "jdbc:sqlite:Vocab.db"; // หรือ path ของคุณ

    /**
     * ดึงคำศัพท์ทั้งหมดตามระดับที่กำหนด
     * @param level เช่น "N5", "N4"
     * @return List ของคำศัพท์
     */
    public List<Vocabulary> findByLevel(String level) {
        List<Vocabulary> vocabList = new ArrayList<>();
        String sql = "SELECT * FROM jlpt_vocabulary WHERE jlpt_level = ?";

        try (Connection conn = DriverManager.getConnection(DATABASE_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, level);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Vocabulary vocab = new Vocabulary(
                        rs.getInt("id"),
                        rs.getString("jlpt_level"),
                        rs.getString("kanji"),
                        rs.getString("hiragana"),
                        rs.getString("romaji"),
                        rs.getString("translation")
                );
                vocabList.add(vocab);
            }
        } catch (SQLException e) {
            System.err.println("Error finding vocabulary by level: " + e.getMessage());
        }
        return vocabList;
    }
}
