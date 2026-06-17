package controller;

import dao.FacultyDAO;
import dao.StudentDAO;
import dao.SubjectDAO;
import dao.GradeDAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.util.converter.DoubleStringConverter;
import model.Faculty;
import model.Student;
import model.Subject;
import model.Grade;
import util.GradeConverter;
import util.ValidationUtil;
import java.util.ArrayList;

public class GradeController {
    @FXML private ComboBox<String> cmbProf, cmbCourse, cmbYear, cmbSection, cmbStudents;
    @FXML private TableView<Grade> tableGrades;
    @FXML private TableColumn<Grade, String> colCode, colName, colEquivalent, colStatus;
    @FXML private TableColumn<Grade, Double> colScore;
    @FXML private Button btnSaveAll;
    @FXML private Label lblStudentID, lblFullName, lblCourse, lblYear, lblSection;

    private final FacultyDAO facultyDAO = new FacultyDAO();
    private final StudentDAO studentDAO = new StudentDAO();
    private final SubjectDAO subjectDAO = new SubjectDAO();
    private final GradeDAO gradeDAO = new GradeDAO();

    private ArrayList<Student> allStudents;
    private Student chosenStudent;

    @FXML
    public void initialize() {
        allStudents = studentDAO.getAllStudents();

        for (Faculty f : facultyDAO.getAllProfessors()) {
            cmbProf.getItems().add(f.getId() + " - " + f.getFullName());
        }
        cmbCourse.setItems(FXCollections.observableArrayList("BSECE","BSME","BSA","BSBA-HRDM","BSBA-MM","BSAM","BSIT","BSENTREP","BSED-ENG","BSED-MATH","BSOA","DICT","DOMT"));
        cmbYear.setItems(FXCollections.observableArrayList("1st Year","2nd Year","3rd Year","4th Year"));
        cmbSection.setItems(FXCollections.observableArrayList("1A","1B","2A","2B","3A","4A"));

        cmbCourse.setOnAction(e -> filterStudentsByClassload());
        cmbYear.setOnAction(e -> filterStudentsByClassload());
        cmbSection.setOnAction(e -> filterStudentsByClassload());

        colCode.setCellValueFactory(new PropertyValueFactory<>("subjectCode"));
        colName.setCellValueFactory(new PropertyValueFactory<>("subjectName"));
        colScore.setCellValueFactory(new PropertyValueFactory<>("score"));
        colEquivalent.setCellValueFactory(new PropertyValueFactory<>("equivalent"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        tableGrades.setEditable(true);
        colScore.setCellFactory(TextFieldTableCell.forTableColumn(new DoubleStringConverter()));
        colScore.setOnEditCommit(event -> {
            Grade g = event.getRowValue();
            double newScore = event.getNewValue();
            g.setScore(newScore);
            g.setEquivalent(GradeConverter.getEquivalent(newScore));
            g.setStatus(GradeConverter.getStatus(g.getEquivalent()));
            tableGrades.refresh();
        });
    }

    private void filterStudentsByClassload() {
        String course = cmbCourse.getValue();
        String year = cmbYear.getValue();
        String section = cmbSection.getValue();

        if (course == null || year == null || section == null) {
            cmbStudents.getItems().clear();
            return;
        }

        ObservableList<String> matchingList = FXCollections.observableArrayList();
        for (Student s : allStudents) {
            if (s.getCourse().equals(course) && s.getYear().equals(year) && s.getSection().equals(section)) {
                matchingList.add(s.getId() + " - " + s.getFullName());
            }
        }
        cmbStudents.setItems(matchingList);
        cmbStudents.setPromptText(matchingList.isEmpty() ? "No matching students found" : "Matching Students (" + matchingList.size() + ")");
    }

    @FXML
    public void handleConfirm() {
        if (cmbStudents.getValue() == null || cmbProf.getValue() == null) {
            ValidationUtil.showAlert(Alert.AlertType.WARNING, "Selection Missing", "Please select a Professor and a Student first.");
            return;
        }

        String studentId = cmbStudents.getValue().split(" - ")[0];
        chosenStudent = allStudents.stream().filter(s -> s.getId().equals(studentId)).findFirst().orElse(null);
        if (chosenStudent == null) return;

        lblStudentID.setText(chosenStudent.getId());
        lblFullName.setText(chosenStudent.getFullName());
        lblCourse.setText(chosenStudent.getCourse());
        lblYear.setText(chosenStudent.getYear());
        lblSection.setText(chosenStudent.getSection());

        String activeProfId = cmbProf.getValue().split(" - ")[0].trim();
        System.out.println("Active Prof ID: " + activeProfId);   // 🔎 Debug print
        ObservableList<Grade> grades = FXCollections.observableArrayList();

        // ✅ Always show subjects for this professor
        for (Subject sub : subjectDAO.getAllSubjects()) {
        	if (activeProfId.equalsIgnoreCase(sub.getProfessorId().trim())) {
        	    Grade existing = gradeDAO.getGrade(chosenStudent.getId(), sub.getCode());
        	    grades.add(existing != null ? existing : new Grade(sub.getCode(), sub.getName(), 0, "", ""));
        	}
        }

        tableGrades.setItems(grades);
        tableGrades.refresh();
    }

    @FXML
    public void saveAllGrades() {
        if (chosenStudent == null) {
            ValidationUtil.showAlert(Alert.AlertType.ERROR, "No Student", "Please select a student first.");
            return;
        }
        for (Grade g : tableGrades.getItems()) {
            gradeDAO.saveOrUpdateGrade(chosenStudent.getId(), g);
        }
        ValidationUtil.showAlert(Alert.AlertType.INFORMATION, "Saved", "All grades updated successfully!");
    }
}
