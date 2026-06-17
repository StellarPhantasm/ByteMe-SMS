package dao;

import database.DBConnection;
import model.Grade;
import java.sql.*;
import java.util.ArrayList;

public class GradeDAO {

    public Grade getGrade(String studentId, String subjectCode) {
        String sql = "SELECT g.*, s.name AS sub_name FROM grades g " +
                     "JOIN subjects s ON g.subject_code = s.code " +
                     "WHERE g.student_id=? AND g.subject_code=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId);
            ps.setString(2, subjectCode);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Grade(
                    rs.getString("subject_code"),
                    rs.getString("sub_name"),
                    rs.getDouble("percentage"),
                    rs.getString("equivalent"),
                    rs.getString("status")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean saveOrUpdateGrade(String studentId, Grade g) {
        String sql = "INSERT INTO grades (student_id, subject_code, percentage, equivalent, status) VALUES (?,?,?,?,?) " +
                     "ON CONFLICT(student_id, subject_code) DO UPDATE SET percentage=?, equivalent=?, status=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId);
            ps.setString(2, g.getSubjectCode());
            ps.setDouble(3, g.getScore());
            ps.setString(4, g.getEquivalent());
            ps.setString(5, g.getStatus());
            ps.setDouble(6, g.getScore());
            ps.setString(7, g.getEquivalent());
            ps.setString(8, g.getStatus());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
