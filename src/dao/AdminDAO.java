package dao;

import models.Admin;
import util.DBConnection;

import java.sql.*;

public class AdminDAO {
    public Admin findByEmailAndPassword(String email, String password) throws SQLException {
        String sql = "SELECT * FROM admins WHERE email = ? AND password = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Admin(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("password")
                );
            }
        }
        return null;
    }
}
