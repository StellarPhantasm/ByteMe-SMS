package controller;

import database.DBConnection;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import util.ReportExportUtil;
import util.SessionManager;
import util.ValidationUtil;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.Map;

// JasperReports Framework Imports
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.design.JasperDesign;
import net.sf.jasperreports.engine.xml.JRXmlLoader;
import net.sf.jasperreports.view.JasperViewer;

public class StudentDashboardController {
    @FXML private Label lblWelcome;
    
    // Schedule Table Mapping
    @FXML private TableView<String[]> tblSchedule;
    @FXML private TableColumn<String[], String> colSchedCode, colSchedName, colSchedDay, colSchedTime, colSchedRoom;

    // Grades Table Mapping
    @FXML private TableView<String[]> tblGrades;
    @FXML private TableColumn<String[], String> colGradeCode, colGradeTitle, colGradeSection, colGradeFinal, colGradeStatus;

    private String currentStudentId;
    private String studentFullName = "Student User";
    private String currentSection = "2A"; 
    private String currentCourse;
    private String currentYear;

    @FXML
    public void initialize() {
    	String email = SessionManager.getUsername();
    	currentStudentId = resolveStudentIdFromEmail(email);
    	if (currentStudentId == null || currentStudentId.isEmpty()) {
    	    currentStudentId = "2026-001-TG"; // fallback
    	}
        
        // Link Schedule Columns
        colSchedCode.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()[0]));
        colSchedName.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()[1]));
        colSchedDay.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()[2]));
        colSchedTime.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()[3]));
        colSchedRoom.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()[4]));

        // Link Separated Grades Columns
        colGradeCode.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()[0]));
        colGradeTitle.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()[1]));
        colGradeSection.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()[2]));
        colGradeFinal.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()[3]));
        colGradeStatus.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()[4]));

        fetchStudentProfile();
        loadStudentData();
    }

    private String resolveStudentIdFromEmail(String email) {
        String studentId = null;
        String query = "SELECT student_id FROM users WHERE LOWER(username) = LOWER(?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, email.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    studentId = rs.getString("student_id");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return studentId;
    }

    private void fetchStudentProfile() {
        String profileQuery = "SELECT firstname, lastname, section, course, year " +
                              "FROM students WHERE LOWER(id) = LOWER(?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(profileQuery)) {

            ps.setString(1, currentStudentId.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    this.studentFullName = rs.getString("firstname") + " " + rs.getString("lastname");
                    this.currentSection = rs.getString("section");
                    this.currentCourse = rs.getString("course");
                    this.currentYear = rs.getString("year");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        lblWelcome.setText("Logged in as: " + studentFullName);
    }

    private void loadStudentData() {
        ObservableList<String[]> scheduleData = FXCollections.observableArrayList();
        ObservableList<String[]> gradeData = FXCollections.observableArrayList();

        String schedQuery = "SELECT code, name, day, start_time, end_time, room FROM subjects";
        
        String gradeQuery = "SELECT TRIM(g.subject_code) AS sub_code, s.name, g.percentage, g.status " +
                            "FROM grades g " +
                            "INNER JOIN subjects s ON TRIM(g.subject_code) = TRIM(s.code) " +
                            "WHERE LOWER(TRIM(g.student_id)) = LOWER(TRIM(?))";

        try (Connection conn = DBConnection.getConnection()) {
            // Load Schedule
            try (PreparedStatement ps = conn.prepareStatement(schedQuery); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    scheduleData.add(new String[]{
                        rs.getString("code"),
                        rs.getString("name"),
                        rs.getString("day"),
                        rs.getString("start_time") + " - " + rs.getString("end_time"),
                        rs.getString("room")
                    });
                }
            }
            tblSchedule.setItems(scheduleData);

            // Load Grades Table Content rows safely
            try (PreparedStatement ps = conn.prepareStatement(gradeQuery)) {
                ps.setString(1, currentStudentId.trim());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        double rawPct = rs.getDouble("percentage");
                        
                        // FIX: Dynamically convert raw percentages into academic marks (e.g., 98.0 -> "1.00")
                        String finalGradeStr = ValidationUtil.convertToDecimalGrade(rawPct);
                        
                        gradeData.add(new String[]{
                            rs.getString("sub_code"),
                            rs.getString("name"),
                            currentSection,
                            finalGradeStr, // Displays the transformed decimal mark perfectly
                            rs.getString("status")
                        });
                    }
                }
            }
            tblGrades.setItems(gradeData);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void handlePrintReportCard() {
        System.out.println("studentId: " + currentStudentId);
        System.out.println("studentName: " + studentFullName);
        System.out.println("course: " + currentCourse);
        System.out.println("year: " + currentYear);
        System.out.println("section: " + currentSection);
        
        ReportExportUtil.exportReportCard(
            currentStudentId,   // student ID
            studentFullName,    // full name
            currentCourse,      // course from DB
            currentYear,        // year from DB
            currentSection      // section from DB
        );
    }

    @FXML
    private void showChangeCredentialsModal() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/ChangeCredentials.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("Change Credentials");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void handleLogout() {
        SessionManager.clear();
        try {
            Stage stage = (Stage) tblSchedule.getScene().getWindow();
            Parent root = FXMLLoader.load(getClass().getResource("/view/Login.fxml"));
            stage.setScene(new Scene(root));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}