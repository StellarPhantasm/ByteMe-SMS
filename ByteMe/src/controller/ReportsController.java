package controller;

import database.DBConnection;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import util.ReportExportUtil;
import util.ValidationUtil;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

import java.io.FileOutputStream;
import java.io.FileWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashSet;
import java.util.Set;

public class ReportsController {
    @FXML private ComboBox<String> cmbCourse, cmbYear, cmbSection, cmbStudent;
    @FXML private VBox resultsContainer;
    @FXML private Label lblClassSize;
    @FXML private TableView<String[]> tblReportSubjects;
    @FXML private TableColumn<String[], String> colSubjectCode, colSubjectName, colGrade, colStatus;

    @FXML
    public void initialize() {
        cmbCourse.setItems(FXCollections.observableArrayList(
            "BSECE", "BSME", "BSA", "BSBA-HRDM", "BSBA-MM", "BSAM", "BSIT", "BSENTREP", "BSED-ENG", "BSED-MATH", "BSOA", "DICT", "DOMT"
        ));
        cmbYear.setItems(FXCollections.observableArrayList("1st Year", "2nd Year", "3rd Year", "4th Year"));
        cmbSection.setItems(FXCollections.observableArrayList("1A", "1B", "2A", "2B", "3A", "4A"));

        // Bind subject-centric columns
        colSubjectCode.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()[0]));
        colSubjectName.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()[1]));
        colGrade.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()[2]));
        colStatus.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()[3]));

        cmbCourse.setOnAction(e -> checkFiltersAndPopulate());
        cmbYear.setOnAction(e -> checkFiltersAndPopulate());
        cmbSection.setOnAction(e -> checkFiltersAndPopulate());
    }

    /** Populate student dropdown based on course/year/section */
    private void checkFiltersAndPopulate() {
        String course = cmbCourse.getValue();
        String year = cmbYear.getValue();
        String section = cmbSection.getValue();

        if (course == null || year == null || section == null) {
            cmbStudent.getItems().clear();
            return;
        }

        Set<String> studentSet = new HashSet<>();

        String query = "SELECT s.id, s.firstname, s.lastname " +
                       "FROM students s " +
                       "WHERE s.course = ? AND s.year = ? AND s.section = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, course);
            ps.setString(2, year);
            ps.setString(3, section);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    studentSet.add(rs.getString("id") + " - " + rs.getString("firstname") + " " + rs.getString("lastname"));
                }
            }

            cmbStudent.setItems(FXCollections.observableArrayList(studentSet));
            cmbStudent.setPromptText(studentSet.isEmpty() ? "No students found" : "Select Student");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /** Confirm selection and load subjects */
    @FXML
    private void handleConfirmSelection() {
        String selectedStudent = cmbStudent.getValue();
        if (selectedStudent == null) {
            ValidationUtil.showAlert(Alert.AlertType.WARNING, "No Student Selected", "Please select a student first.");
            return;
        }
        loadSubjectsForStudent();
    }

    /** Load subjects for the selected student */
    private void loadSubjectsForStudent() {
        String selectedStudent = cmbStudent.getValue();
        if (selectedStudent == null) {
            resultsContainer.setVisible(false);
            return;
        }

        String studentId = selectedStudent.split(" - ")[0].trim();
        ObservableList<String[]> subjectData = FXCollections.observableArrayList();

        String query = "SELECT sub.code, sub.name, g.percentage, g.status " +
                       "FROM subjects sub " +
                       "LEFT JOIN grades g ON TRIM(sub.code) = TRIM(g.subject_code) AND TRIM(g.student_id) = ? " +
                       "ORDER BY sub.code ASC";

        System.out.println("Loading subjects for student: " + studentId); // Debug

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String grade = rs.getString("percentage");
                    if (grade == null || grade.equals("0.0")) grade = "INC";

                    subjectData.add(new String[]{
                        rs.getString("code"),
                        rs.getString("name"),
                        grade,
                        rs.getString("status") != null ? rs.getString("status") : ""
                    });
                }
            }

            tblReportSubjects.setItems(subjectData);
            lblClassSize.setText("Total Subjects: " + subjectData.size());
            resultsContainer.setVisible(true);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /** Export selected student's report card */
    @FXML
    public void handleExportFilteredReport() {
        String selectedStudent = cmbStudent.getValue();
        if (selectedStudent == null) {
            ValidationUtil.showAlert(Alert.AlertType.WARNING,
                "No Student Selected", "Please select a student first.");
            return;
        }

        // Parse student ID and name from dropdown value
        String studentId = selectedStudent.split(" - ")[0].trim();
        String studentName = selectedStudent.split(" - ")[1].trim();

        // Reuse the shared export utility
        ReportExportUtil.exportReportCard(
            studentId,
            studentName,
            cmbCourse.getValue(),
            cmbYear.getValue(),
            cmbSection.getValue()
        );
    }
}
