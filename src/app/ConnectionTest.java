package app;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import util.ActivityLogger;
import util.DBConnection;

/** Temporary class to prove Stage 3 works. Delete or ignore after Stage 4. */
public class ConnectionTest {

    public static void main(String[] args) {
        String sql = "SELECT COUNT(*) FROM candidates WHERE profile_status = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "ACTIVE");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    System.out.println("Database connected. Active candidates: " + rs.getInt(1));
                }
            }
            ActivityLogger.log("Connection test successful");

        } catch (SQLException e) {
            System.err.println("Database connection FAILED: " + e.getMessage());
        }
    }
}
