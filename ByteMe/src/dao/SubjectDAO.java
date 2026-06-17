package dao;

import database.DBConnection;
import model.Subject;
import java.sql.*;
import java.util.ArrayList;

public class SubjectDAO {
    public ArrayList<Subject> getAllSubjects() {
        ArrayList<Subject> list = new ArrayList<>();
        String sql = """
                SELECT s.code, s.name, s.day, s.start_time, s.end_time, s.room, 
                       s.professor_id, f.first_name || ' ' || f.last_name AS professor_name
                FROM subjects s
                LEFT JOIN faculty f ON s.professor_id = f.faculty_id
                """;
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Subject(
                    rs.getString("code"), rs.getString("name"), rs.getString("day"),
                    rs.getString("start_time"), rs.getString("end_time"), rs.getString("room"),
                    rs.getString("professor_id"), rs.getString("professor_name") // changed to String
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean addSubject(Subject s) {
        String sql = "INSERT INTO subjects VALUES (?, ?, ?, ?, ?, ?, NULL)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getCode());
            ps.setString(2, s.getName());
            ps.setString(3, s.getDay());
            ps.setString(4, s.getStartTime());
            ps.setString(5, s.getEndTime());
            ps.setString(6, s.getRoom());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean updateSubject(Subject s) {
        String sql = "UPDATE subjects SET name=?, day=?, start_time=?, end_time=?, room=?, professor_id=?, professor_name=? WHERE code=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getName());
            ps.setString(2, s.getDay());
            ps.setString(3, s.getStartTime());
            ps.setString(4, s.getEndTime());
            ps.setString(5, s.getRoom());
            ps.setString(6, s.getProfessorId());
            ps.setString(7, s.getProfessorName());
            ps.setString(8, s.getCode());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteSubject(String code) {
        String sql = "DELETE FROM subjects WHERE code=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean assignProfToSubject(String profId, String subjectCode) { // changed to String
        String countSql = "SELECT COUNT(*) FROM subjects WHERE professor_id = ?";
        String updateSql = "UPDATE subjects SET professor_id = ? WHERE code = ?";
        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement psCount = conn.prepareStatement(countSql)) {
                psCount.setString(1, profId); // changed to setString
                ResultSet rs = psCount.executeQuery();
                if (rs.next() && rs.getInt(1) >= 3) return false; // Rule validation max 3
            }
            try (PreparedStatement psUpdate = conn.prepareStatement(updateSql)) {
                psUpdate.setString(1, profId); // changed to setString
                psUpdate.setString(2, subjectCode);
                return psUpdate.executeUpdate() > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
}
