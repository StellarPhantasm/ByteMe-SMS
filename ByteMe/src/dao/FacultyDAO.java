package dao;

import database.DBConnection;
import model.Faculty;
import java.sql.*;
import java.util.ArrayList;

public class FacultyDAO {
    public ArrayList<Faculty> getAllProfessors() {
        ArrayList<Faculty> list = new ArrayList<>();
        String sql = "SELECT f.*, \r\n"
        		+ "       (SELECT COUNT(*) FROM subjects s WHERE s.professor_id = f.faculty_id) AS assigned \r\n"
        		+ "FROM faculty f\r\n"
        		+ "ORDER BY f.faculty_id";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Faculty(
                    rs.getString("faculty_id"), rs.getString("first_name"), rs.getString("last_name"),
                    rs.getInt("age"), rs.getString("email"), rs.getInt("assigned")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    private String generateFacultyID(Connection conn) throws SQLException {
        String sql = "SELECT faculty_id FROM faculty ORDER BY faculty_id DESC LIMIT 1";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                String lastId = rs.getString("faculty_id"); // e.g., FAC001
                int num = Integer.parseInt(lastId.substring(3)); // extract 001
                num++;
                return String.format("FAC%03d", num); // FAC002
            }
        }
        return "FAC001"; // default if no record exists
    }

    public boolean addFaculty(String fName, String lName, int age, String email) {
        String sql = "INSERT INTO faculty (faculty_id, first_name, last_name, age, email) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            String newId = generateFacultyID(conn);
            
            ps.setString(1, newId);
            ps.setString(2, fName);
            ps.setString(3, lName);
            ps.setInt(4, age);
            ps.setString(5, email);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateFaculty(Faculty faculty) {
        String sql = "UPDATE faculty SET first_name=?, last_name=?, age=?, email=? WHERE faculty_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, faculty.getFirstName());
            stmt.setString(2, faculty.getLastName());
            stmt.setInt(3, faculty.getAge());
            stmt.setString(4, faculty.getEmail());
            stmt.setString(5, faculty.getId());   // Faculty.getId() returns String like "FAC001"
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean deleteFaculty(String facultyId) {
        String sql = "DELETE FROM faculty WHERE faculty_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, facultyId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}