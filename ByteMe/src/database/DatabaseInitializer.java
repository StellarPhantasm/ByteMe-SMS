package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class DatabaseInitializer {
    public static void initialize() {
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Create Tables
            stmt.execute("CREATE TABLE IF NOT EXISTS users (" +
                    "username TEXT PRIMARY KEY, password TEXT, role TEXT)");

            stmt.execute("CREATE TABLE IF NOT EXISTS faculty (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, firstname TEXT, lastname TEXT, age INTEGER, email TEXT UNIQUE)");

            stmt.execute("CREATE TABLE IF NOT EXISTS subjects (" +
                    "code TEXT PRIMARY KEY, name TEXT, day TEXT, start_time TEXT, end_time TEXT, room TEXT, professor_id INTEGER DEFAULT NULL)");

            stmt.execute("CREATE TABLE IF NOT EXISTS students (" +
                    "id TEXT PRIMARY KEY, firstname TEXT, lastname TEXT, age INTEGER, email TEXT UNIQUE, course TEXT, year TEXT, section TEXT)");

            stmt.execute("CREATE TABLE IF NOT EXISTS grades (" +
                    "student_id TEXT, subject_code TEXT, percentage REAL, equivalent TEXT, status TEXT, PRIMARY KEY(student_id, subject_code))");

            // Seed Default Admin Account
            stmt.execute("INSERT OR IGNORE INTO users (username, password, role) VALUES ('admin', 'admin123', 'FACULTY')");

            // Seed Faculty Data if empty
            ResultSet rsProf = stmt.executeQuery("SELECT COUNT(*) FROM faculty");
            if (rsProf.next() && rsProf.getInt(1) == 0) {
                stmt.execute("INSERT INTO faculty (firstname, lastname, age, email) VALUES ('John', 'Dela Cruz', 42, 'john.delacruz@pup.edu.ph')");
                stmt.execute("INSERT INTO faculty (firstname, lastname, age, email) VALUES ('Maria', 'Santos', 39, 'maria.santos@pup.edu.ph')");
            }

            // Seed Subjects Data if empty
            ResultSet rsSubj = stmt.executeQuery("SELECT COUNT(*) FROM subjects");
            if (rsSubj.next() && rsSubj.getInt(1) == 0) {
                stmt.execute("INSERT INTO subjects VALUES ('WEB101', 'Web Systems and Technologies', 'Monday', '08:00', '11:00', 'Room 301', 1)");
                stmt.execute("INSERT INTO subjects VALUES ('COMP102', 'Computer Programming 2', 'Tuesday', '13:00', '16:00', 'Lab 1', 1)");
                stmt.execute("INSERT INTO subjects VALUES ('DBMS101', 'Database Management System', 'Wednesday', '09:00', '12:00', 'Room 402', 1)");
                stmt.execute("INSERT INTO subjects VALUES ('OOP101', 'Object-Oriented Programming', 'Thursday', '08:00', '11:00', 'Lab 2', 2)");
                stmt.execute("INSERT INTO subjects VALUES ('DSA101', 'Data Structures and Algorithms', 'Friday', '10:00', '13:00', 'Room 204', 2)");
                stmt.execute("INSERT INTO subjects VALUES ('HCI101', 'Human Computer Interaction', 'Saturday', '14:00', '17:00', 'Room 105', 2)");
            }

            // Seed 30 Filipino DIT Students if empty
            ResultSet rsStud = stmt.executeQuery("SELECT COUNT(*) FROM students");
            if (rsStud.next() && rsStud.getInt(1) == 0) {
                String[] firstNames = {
                    "Juan", "Maria Clara", "Mark", "Princess", "John Lloyd", "Althea", "Angelo", "Janine", "Jerome", "Nicole",
                    "Christian", "Ronalyn", "Alden", "Maine", "Daniel", "Kathryn", "Enrique", "Liza", "James", "Nadine",
                    "Joshua", "Julia", "Gerald", "Kim", "Piolo", "Bea", "John Cruz", "Sarah", "Mateo", "Catriona"
                };
                String[] lastNames = {
                    "Santos", "Reyes", "Cruz", "Bautista", "Ocampo", "Aquino", "Garcia", "Mendoza", "Torres", "Tomas",
                    "Dizon", "Gonzales", "Villanueva", "Ramos", "Castro", "Luna", "Soriano", "De Leon", "Santiaguel", "Pascual",
                    "Mercado", "Del Rosario", "Valenzuela", "Salvador", "Agoncillo", "Bernardo", "Padilla", "Lustre", "Reid", "Gray"
                };

                String insertStudentSQL = "INSERT INTO students VALUES (?, ?, ?, ?, ?, 'DICT', '2nd Year', '2A')";
                String insertUserSQL = "INSERT INTO users VALUES (?, 'pup123', 'STUDENT')";
                String insertGradeSQL = "INSERT INTO grades (student_id, subject_code, percentage, equivalent, status) VALUES (?, ?, 0.0, '', 'INC')";

                String[] subjects = {"WEB101", "COMP102", "DBMS101", "OOP101", "DSA101", "HCI101"};

                for (int i = 0; i < 30; i++) {
                    String studentId = String.format("2026-%03d-TG", i + 1);
                    String email = firstNames[i].toLowerCase().replace(" ", "") + "." + lastNames[i].toLowerCase() + "@pup.edu.ph";
                    
                    // Insert into Student table
                    try (PreparedStatement ps = conn.prepareStatement(insertStudentSQL)) {
                        ps.setString(1, studentId);
                        ps.setString(2, firstNames[i]);
                        ps.setString(3, lastNames[i]);
                        ps.setInt(4, 19);
                        ps.setString(5, email);
                        ps.executeUpdate();
                    }

                    // Insert into Users table
                    try (PreparedStatement ps = conn.prepareStatement(insertUserSQL)) {
                        ps.setString(1, studentId);
                        ps.executeUpdate();
                    }

                    // Auto-assign student to all 6 core preloaded subjects with default 'INC'
                    for (String subject : subjects) {
                        try (PreparedStatement ps = conn.prepareStatement(insertGradeSQL)) {
                            ps.setString(1, studentId);
                            ps.setString(2, subject);
                            ps.executeUpdate();
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}