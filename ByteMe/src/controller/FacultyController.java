package controller;

import dao.FacultyDAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import model.Faculty;
import util.ValidationUtil;

public class FacultyController {
    @FXML private TextField txtFName, txtLName, txtAge, txtEmail;
    @FXML private TableView<Faculty> tableFaculty;
    @FXML private TableColumn<Faculty, String> colID, colFN, colLN, colEmail;
    @FXML private TableColumn<Faculty, Integer> colAge, colAssigned, colRemaining;
    @FXML private Button btnSave;

    private final FacultyDAO facultyDAO = new FacultyDAO();

    @FXML
    public void initialize() {
        colID.setCellValueFactory(new PropertyValueFactory<>("id"));          // matches Faculty.getId()
        colFN.setCellValueFactory(new PropertyValueFactory<>("firstName"));   // matches Faculty.getFirstName()
        colLN.setCellValueFactory(new PropertyValueFactory<>("lastName"));    // matches Faculty.getLastName()
        colAge.setCellValueFactory(new PropertyValueFactory<>("age"));        // matches Faculty.getAge()
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));    // matches Faculty.getEmail()
        colAssigned.setCellValueFactory(new PropertyValueFactory<>("subjectsAssigned"));
        colRemaining.setCellValueFactory(new PropertyValueFactory<>("remainingSlots"));
        colRemaining.setVisible(false);
        loadTable();
        
        // Listener: when a row is clicked, fill the fields
        tableFaculty.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                txtFName.setText(newSel.getFirstName());
                txtLName.setText(newSel.getLastName());
                txtAge.setText(String.valueOf(newSel.getAge()));
                txtEmail.setText(newSel.getEmail());
                btnSave.setText("Update Professor");
            } else {
                // If selection cleared, reset fields and button text
                txtFName.clear(); txtLName.clear(); txtAge.clear(); txtEmail.clear();
                btnSave.setText("Add Professor");
            }
        });
    }

    private void loadTable() {
        ObservableList<Faculty> data = FXCollections.observableArrayList(facultyDAO.getAllProfessors());
        tableFaculty.setItems(data);
    }

    @FXML
    public void saveProf() {
        Faculty selected = tableFaculty.getSelectionModel().getSelectedItem();

        if (txtFName.getText().isEmpty() || txtLName.getText().isEmpty() || txtAge.getText().isEmpty() || txtEmail.getText().isEmpty()) {
            ValidationUtil.showAlert(Alert.AlertType.ERROR, "Blank Fields", "Please fill out all fields.");
            return;
        }

        int age = Integer.parseInt(txtAge.getText());
        if (age < 18) {
            ValidationUtil.showAlert(Alert.AlertType.ERROR, "Age Rule", "Age must be 18 and above.");
            return;
        }
        if (!ValidationUtil.isValidEmail(txtEmail.getText())) {
            ValidationUtil.showAlert(Alert.AlertType.ERROR, "Format Error", "Valid email format required.");
            return;
        }

        if (selected == null) {
            // Add new
            if (facultyDAO.addFaculty(txtFName.getText(), txtLName.getText(), age, txtEmail.getText())) {
                loadTable();
                new Alert(Alert.AlertType.INFORMATION, "Faculty successfully created.").showAndWait();
            } else {
                ValidationUtil.showAlert(Alert.AlertType.ERROR, "Duplicate", "Email already exists.");
            }
        } else {
            // Update existing
            selected.setFirstName(txtFName.getText());
            selected.setLastName(txtLName.getText());
            selected.setAge(age);
            selected.setEmail(txtEmail.getText());

            if (facultyDAO.updateFaculty(selected)) {
                loadTable();
                new Alert(Alert.AlertType.INFORMATION, "Faculty successfully updated.").showAndWait();
            } else {
                ValidationUtil.showAlert(Alert.AlertType.ERROR, "Update Failed", "Could not update faculty.");
            }
        }

        txtFName.clear(); txtLName.clear(); txtAge.clear(); txtEmail.clear();
        tableFaculty.getSelectionModel().clearSelection();
        btnSave.setText("Add Professor"); // reset after save
    }
    
    @FXML
    public void deleteProf() {
        Faculty selected = tableFaculty.getSelectionModel().getSelectedItem();
        if (selected == null) {
            ValidationUtil.showAlert(Alert.AlertType.ERROR, "No Selection", "Please select a faculty to delete.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, 
            "Are you sure you want to delete " + selected.getFullName() + "?", 
            ButtonType.YES, ButtonType.NO);
        confirm.showAndWait();

        if (confirm.getResult() == ButtonType.YES) {
            if (facultyDAO.deleteFaculty(selected.getId())) {
                loadTable();
                txtFName.clear(); txtLName.clear(); txtAge.clear(); txtEmail.clear();
                tableFaculty.getSelectionModel().clearSelection();
                new Alert(Alert.AlertType.INFORMATION, "Faculty successfully deleted.").showAndWait();
            } else {
                ValidationUtil.showAlert(Alert.AlertType.ERROR, "Delete Failed", "Could not delete faculty.");
            }
        }
    }
}