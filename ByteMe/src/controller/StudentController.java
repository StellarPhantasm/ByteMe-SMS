package controller;

import dao.StudentDAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import model.Student;
import util.ValidationUtil;

public class StudentController {
    @FXML private TextField txtFName, txtLName, txtAge, txtEmail;
    @FXML private ComboBox<String> cmbCourse, cmbYear, cmbSection;
    @FXML private TableView<Student> tableStudents;
    @FXML private TableColumn<Student, String> colID, colFName, colLName, colEmail, colCourse, colYear, colSection;
    @FXML private TableColumn<Student, Integer> colAge;
    @FXML private Button btnSave;

    private final StudentDAO studentDAO = new StudentDAO();

    @FXML
    public void initialize() {
        cmbCourse.setItems(FXCollections.observableArrayList(
            "BSECE", "BSME", "BSA", "BSBA-HRDM", "BSBA-MM", "BSAM", "BSIT", "BSENTREP", "BSED-ENG", "BSED-MATH", "BSOA", "DICT", "DOMT"
        ));
        cmbYear.setItems(FXCollections.observableArrayList("1st Year", "2nd Year", "3rd Year", "4th Year"));
        cmbSection.setItems(FXCollections.observableArrayList("1A", "1B", "2A", "2B", "3A", "4A"));

        colID.setCellValueFactory(new PropertyValueFactory<>("id"));
        colFName.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        colLName.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        colAge.setCellValueFactory(new PropertyValueFactory<>("age"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colCourse.setCellValueFactory(new PropertyValueFactory<>("course"));
        colYear.setCellValueFactory(new PropertyValueFactory<>("year"));
        colSection.setCellValueFactory(new PropertyValueFactory<>("section"));

        loadTable();
        
        // Listener: when a row is clicked, fill fields and switch button text
        tableStudents.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                txtFName.setText(newSel.getFirstName());
                txtLName.setText(newSel.getLastName());
                txtAge.setText(String.valueOf(newSel.getAge()));
                txtEmail.setText(newSel.getEmail());
                cmbCourse.setValue(newSel.getCourse());
                cmbYear.setValue(newSel.getYear());
                cmbSection.setValue(newSel.getSection());
                btnSave.setText("Update Student");
            } else {
                txtFName.clear(); txtLName.clear(); txtAge.clear(); txtEmail.clear();
                cmbCourse.getSelectionModel().clearSelection();
                cmbYear.getSelectionModel().clearSelection();
                cmbSection.getSelectionModel().clearSelection();
                btnSave.setText("Add Student");
            }
        });
    }

    private void loadTable() {
        tableStudents.setItems(FXCollections.observableArrayList(studentDAO.getAllStudents()));
    }

    @FXML
    public void saveStudent() {
        Student selected = tableStudents.getSelectionModel().getSelectedItem();

        if (txtFName.getText().isEmpty() || txtLName.getText().isEmpty() || txtAge.getText().isEmpty() || txtEmail.getText().isEmpty() ||
            cmbCourse.getValue() == null || cmbYear.getValue() == null || cmbSection.getValue() == null) {
            ValidationUtil.showAlert(Alert.AlertType.ERROR, "Blank Fields", "Please fill out all fields.");
            return;
        }

        int age;
        try {
            age = Integer.parseInt(txtAge.getText());
        } catch (NumberFormatException e) {
            ValidationUtil.showAlert(Alert.AlertType.ERROR, "Format Error", "Age must be a number.");
            return;
        }

        if (age < 18) {
            ValidationUtil.showAlert(Alert.AlertType.ERROR, "Age Violation", "Age must be >= 18");
            return;
        }

        if (!ValidationUtil.isValidEmail(txtEmail.getText())) {
            ValidationUtil.showAlert(Alert.AlertType.ERROR, "Email Error", "Valid email format required.");
            return;
        }

        if (selected == null) {
            // ADD new student
            String autoID = studentDAO.generateStudentID();
            Student s = new Student(autoID, txtFName.getText(), txtLName.getText(), age,
                                    txtEmail.getText(), cmbCourse.getValue(),
                                    cmbYear.getValue(), cmbSection.getValue());

            if (studentDAO.addStudent(s)) {
                loadTable();
                new Alert(Alert.AlertType.INFORMATION, "Student successfully created.").showAndWait();
            } else {
                ValidationUtil.showAlert(Alert.AlertType.ERROR, "Conflict", "Email already exists.");
            }
        } else {
            // UPDATE existing student
            selected.setFirstName(txtFName.getText());
            selected.setLastName(txtLName.getText());
            selected.setAge(age);
            selected.setEmail(txtEmail.getText());
            selected.setCourse(cmbCourse.getValue());
            selected.setYear(cmbYear.getValue());
            selected.setSection(cmbSection.getValue());

            if (studentDAO.updateStudent(selected)) {
                loadTable();
                new Alert(Alert.AlertType.INFORMATION, "Student successfully updated.").showAndWait();
            } else {
                ValidationUtil.showAlert(Alert.AlertType.ERROR, "Update Failed", "Could not update student.");
            }
        }

        // Reset fields and button
        txtFName.clear(); txtLName.clear(); txtAge.clear(); txtEmail.clear();
        cmbCourse.getSelectionModel().clearSelection();
        cmbYear.getSelectionModel().clearSelection();
        cmbSection.getSelectionModel().clearSelection();
        tableStudents.getSelectionModel().clearSelection();
        btnSave.setText("Add Student");
    }

    @FXML
    public void deleteStudent() {
        Student selected = tableStudents.getSelectionModel().getSelectedItem();
        if (selected == null) {
            ValidationUtil.showAlert(Alert.AlertType.ERROR, "No Selection", "Please select a student to delete.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
            "Are you sure you want to delete " + selected.getFullName() + "?",
            ButtonType.YES, ButtonType.NO);
        confirm.showAndWait();

        if (confirm.getResult() == ButtonType.YES) {
            if (studentDAO.deleteStudent(selected.getId())) {
                loadTable();
                txtFName.clear(); txtLName.clear(); txtAge.clear(); txtEmail.clear();
                cmbCourse.getSelectionModel().clearSelection();
                cmbYear.getSelectionModel().clearSelection();
                cmbSection.getSelectionModel().clearSelection();
                tableStudents.getSelectionModel().clearSelection();
                new Alert(Alert.AlertType.INFORMATION, "Student successfully deleted.").showAndWait();
            } else {
                ValidationUtil.showAlert(Alert.AlertType.ERROR, "Delete Failed", "Could not delete student.");
            }
        }
    }
}