package dao;

import database.DBConnection;
import util.HashUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class UserDAO {

    public boolean validateLogin(String username, String password, String expectedRole) {
        String sql = "SELECT password, role FROM users WHERE username = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String dbHash = rs.getString("password");
                String dbRole = rs.getString("role");

                // Compare hashed input with stored hash
                return dbHash.equals(HashUtil.hashPassword(password)) && dbRole.equals(expectedRole);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean changePassword(String username, String newPassword) {
        String sql = "UPDATE users SET password = ? WHERE username = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, HashUtil.hashPassword(newPassword)); // hash before saving
            ps.setString(2, username);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean usernameExists(String username) {
        String query = "SELECT username FROM users WHERE username = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateCredentials(String currentUsername, String newUsername, String newPassword) {
        StringBuilder query = new StringBuilder("UPDATE users SET ");
        boolean hasUsername = newUsername != null && !newUsername.isEmpty();
        boolean hasPassword = newPassword != null && !newPassword.isEmpty();

        if (hasUsername) query.append("username = ?");
        if (hasPassword) {
            if (hasUsername) query.append(", ");
            query.append("password = ?");
        }
        query.append(" WHERE username = ?");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query.toString())) {

            int index = 1;
            if (hasUsername) ps.setString(index++, newUsername);
            if (hasPassword) ps.setString(index++, HashUtil.hashPassword(newPassword)); // hash before saving
            ps.setString(index, currentUsername);

            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
