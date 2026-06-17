package util;

import database.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class PasswordMigration {
	/*
    public static void main(String[] args) {
        String selectSQL = "SELECT user_id, password FROM users";
        String updateSQL = "UPDATE users SET password = ? WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement selectStmt = conn.prepareStatement(selectSQL);
             ResultSet rs = selectStmt.executeQuery()) {

            while (rs.next()) {
                int userId = rs.getInt("user_id");
                String plainPassword = rs.getString("password");
                String hashedPassword = HashUtil.hashPassword(plainPassword);

                try (PreparedStatement updateStmt = conn.prepareStatement(updateSQL)) {
                    updateStmt.setString(1, hashedPassword);
                    updateStmt.setInt(2, userId);
                    updateStmt.executeUpdate();
                }
            }

            System.out.println("Passwords successfully hashed!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    */
}
