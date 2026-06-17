package dao;

import database.DBConnection;
import model.Student;
import java.sql.*;
import java.util.ArrayList;

public class StudentDAO {
    public ArrayList<Student> getAllStudents() {
        ArrayList<Student> list = new ArrayList<>();
        String sql = "SELECT * FROM students ORDER BY course, year, section";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Student(
                    rs.getString("id"), rs.getString("firstname"), rs.getString("lastname"),
                    rs.getInt("age"), rs.getString("email"), rs.getString("course"),
                    rs.getString("year"), rs.getString("section")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public String generateStudentID() {
        String sql = "SELECT id FROM students ORDER BY id DESC LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                String lastId = rs.getString("id"); // e.g., 2026-001-TG
                int num = Integer.parseInt(lastId.substring(5, 8)); // extract 001
                num++;
                return String.format("2026-%03d-TG", num);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "2026-001-TG";
    }

    public boolean addStudent(Student s) {
        String sqlStudent = "INSERT INTO students (id, firstname, lastname, age, email, course, year, section) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        String sqlUser = "INSERT INTO users (student_id, username, password, role) VALUES (?, ?, 'pup123', 'STUDENT')";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps1 = conn.prepareStatement(sqlStudent);
                 PreparedStatement ps2 = conn.prepareStatement(sqlUser)) {

                ps1.setString(1, s.getId());
                ps1.setString(2, s.getFirstName());
                ps1.setString(3, s.getLastName());
                ps1.setInt(4, s.getAge());
                ps1.setString(5, s.getEmail());
                ps1.setString(6, s.getCourse());
                ps1.setString(7, s.getYear());
                ps1.setString(8, s.getSection());
                ps1.executeUpdate();

                ps2.setString(1, s.getId());
                ps2.setString(2, s.getEmail());
                ps2.executeUpdate();

                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                // Print the full error to console
                e.printStackTrace();  
                // Or log a custom message
                System.err.println("Database error while adding student: " + e.getMessage());
                return false;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public boolean updateStudent(Student s) {
        String sql = "UPDATE students SET firstname=?, lastname=?, age=?, email=?, course=?, year=?, section=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getFirstName());
            ps.setString(2, s.getLastName());
            ps.setInt(3, s.getAge());
            ps.setString(4, s.getEmail());
            ps.setString(5, s.getCourse());
            ps.setString(6, s.getYear());
            ps.setString(7, s.getSection());
            ps.setString(8, s.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteStudent(String studentId) {
        String sql = "DELETE FROM students WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}