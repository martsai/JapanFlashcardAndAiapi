import java.sql.*;

public class TestDB {
    public static void main(String[] args) {
        String url = "jdbc:sqlite:E:\\JAva\\JA\\DB\\Vocab.db";

        String sql = "SELECT * FROM vocabulary";

        try (Connection conn = DriverManager.getConnection(url);
             Statement stmt  = conn.createStatement();
             ResultSet rs    = stmt.executeQuery(sql)){

            while (rs.next()) {
                System.out.println(
                        "Kanji: " + rs.getString("kanji") + ", " +
                                "Kana: " + rs.getString("kana") + ", " +
                                "Romaji: " + rs.getString("romaji") + ", " +
                                "Meaning: " + rs.getString("thai_meaning"));
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
}
