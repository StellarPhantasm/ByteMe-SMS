package controller;

import dao.FacultyDAO;
import dao.SubjectDAO;
import javafx.fxml.FXML;
import javafx.collections.FXCollections;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import model.Faculty;
import model.Subject;
import util.ValidationUtil;
import java.util.ArrayList;

public class AssignmentController {
    @FXML private ComboBox<String> cmbProf;
    @FXML private ComboBox<String> cmbSubject;
    @FXML private TableView<Subject> tableAssignments;
    @FXML private TableColumn<Subject, String> colSubjectCode, colSubjectName, colProfessorId, colProfessorName;

    private final FacultyDAO facultyDAO = new FacultyDAO();
    private final SubjectDAO subjectDAO = new SubjectDAO();
    private ArrayList<Faculty> profs;
    private ArrayList<Subject> subjs;

    @FXML
    public void initialize() {
        profs = facultyDAO.getAllProfessors();
        subjs = subjectDAO.getAllSubjects();

        for (Faculty f : profs) {
            cmbProf.getItems().add(f.getId() + " - " + f.getFullName());
        }
        for (Subject s : subjs) {
            cmbSubject.getItems().add(s.getCode());
        }

        // TableView setup
        colSubjectCode.setCellValueFactory(new PropertyValueFactory<>("code"));
        colSubjectName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colProfessorId.setCellValueFactory(new PropertyValueFactory<>("professorId"));
        // If you add professorName to Subject model via JOIN, bind it here:
        colProfessorName.setCellValueFactory(new PropertyValueFactory<>("professorName"));

        loadAssignments();
    }

    private void loadAssignments() {
        tableAssignments.setItems(FXCollections.observableArrayList(subjectDAO.getAllSubjects()));
    }

    @FXML
    public void handleAssign() {
        if (cmbProf.getValue() == null || cmbSubject.getValue() == null) {
            ValidationUtil.showAlert(Alert.AlertType.ERROR, "Error", "Please fill out all fields.");
            return;
        }

        String pId = cmbProf.getValue().split(" - ")[0];
        String sCode = cmbSubject.getValue();

        if (subjectDAO.assignProfToSubject(pId, sCode)) {
            ValidationUtil.showAlert(Alert.AlertType.INFORMATION, "Success", "Assigned successfully!");
            loadAssignments(); // refresh table after assignment
        } else {
            ValidationUtil.showAlert(Alert.AlertType.ERROR, "Limit Reached", "Professor cannot handle more than 3 subjects.");
        }
    }
}
