package controller;

import dao.SubjectDAO;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import model.Subject;
import util.ValidationUtil;

public class SubjectController {
    @FXML private TextField txtCode, txtName, txtStart, txtEnd, txtRoom;
    @FXML private ComboBox<String> cmbDay;
    @FXML private TableView<Subject> tableSubjects;
    @FXML private TableColumn<Subject, String> colCode, colName, colDay, colStart, colEnd, colRoom, colProfessor;
    @FXML private Button btnSave, btnDelete;
    
    private final SubjectDAO subjectDAO = new SubjectDAO();

    @FXML
    public void initialize() {
        cmbDay.setItems(FXCollections.observableArrayList("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"));
        colCode.setCellValueFactory(new PropertyValueFactory<>("code"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colDay.setCellValueFactory(new PropertyValueFactory<>("day"));
        colStart.setCellValueFactory(new PropertyValueFactory<>("startTime"));
        colEnd.setCellValueFactory(new PropertyValueFactory<>("endTime"));
        colRoom.setCellValueFactory(new PropertyValueFactory<>("room"));
        colProfessor.setCellValueFactory(new PropertyValueFactory<>("professorId"));
        loadTable();
        
        // Switch button text when row selected
        tableSubjects.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                txtCode.setText(newSel.getCode());
                txtName.setText(newSel.getName());
                cmbDay.setValue(newSel.getDay());
                txtStart.setText(newSel.getStartTime());
                txtEnd.setText(newSel.getEndTime());
                txtRoom.setText(newSel.getRoom());
                btnSave.setText("Update Subject");
            } else {
                clearFields();
                btnSave.setText("Add Subject");
            }
        });
    }

    private void loadTable() {
        tableSubjects.setItems(FXCollections.observableArrayList(subjectDAO.getAllSubjects()));
    }

    @FXML
    public void saveSubject() {
        Subject selected = tableSubjects.getSelectionModel().getSelectedItem();

        if (txtCode.getText().isEmpty() || txtName.getText().isEmpty() || txtStart.getText().isEmpty() ||
            txtEnd.getText().isEmpty() || txtRoom.getText().isEmpty() || cmbDay.getValue() == null) {
            ValidationUtil.showAlert(Alert.AlertType.ERROR, "Missing info", "Please fill out all fields.");
            return;
        }

        if (selected == null) {
            // ADD
            Subject s = new Subject(txtCode.getText(), txtName.getText(), cmbDay.getValue(),
                                    txtStart.getText(), txtEnd.getText(), txtRoom.getText(),
                                    null, null);
            if (subjectDAO.addSubject(s)) {
                loadTable();
                new Alert(Alert.AlertType.INFORMATION, "Subject successfully created.").showAndWait();
            } else {
                ValidationUtil.showAlert(Alert.AlertType.ERROR, "Duplicate", "Subject code already exists.");
            }
        } else {
            // UPDATE
            selected.setName(txtName.getText());
            selected.setDay(cmbDay.getValue());
            selected.setStartTime(txtStart.getText());
            selected.setEndTime(txtEnd.getText());
            selected.setRoom(txtRoom.getText());

            if (subjectDAO.updateSubject(selected)) {
                loadTable();
                new Alert(Alert.AlertType.INFORMATION, "Subject successfully updated.").showAndWait();
            } else {
                ValidationUtil.showAlert(Alert.AlertType.ERROR, "Update Failed", "Could not update subject.");
            }
        }

        clearFields();
        btnSave.setText("Add Subject");
    }

    @FXML
    public void deleteSubject() {
        Subject selected = tableSubjects.getSelectionModel().getSelectedItem();
        if (selected == null) {
            ValidationUtil.showAlert(Alert.AlertType.ERROR, "No Selection", "Please select a subject to delete.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
            "Delete subject " + selected.getName() + "?", ButtonType.YES, ButtonType.NO);
        confirm.showAndWait();

        if (confirm.getResult() == ButtonType.YES) {
            if (subjectDAO.deleteSubject(selected.getCode())) {
                loadTable();
                clearFields();
                new Alert(Alert.AlertType.INFORMATION, "Subject successfully deleted.").showAndWait();
            } else {
                ValidationUtil.showAlert(Alert.AlertType.ERROR, "Delete Failed", "Could not delete subject.");
            }
        }
    }

    private void clearFields() {
        txtCode.clear(); txtName.clear(); txtStart.clear(); txtEnd.clear(); txtRoom.clear();
        cmbDay.getSelectionModel().clearSelection();
        tableSubjects.getSelectionModel().clearSelection();
    }
}