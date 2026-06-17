package controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import util.SessionManager;
import javafx.scene.control.Alert;

public class MainController {
    @FXML private StackPane contentArea;

    private void changeView(String fxml) {
        try {
            Parent view = FXMLLoader.load(getClass().getResource(fxml));
            contentArea.getChildren().setAll(view);
        } catch (Exception e) {
            e.printStackTrace();
            // Optional: show a dialog
            Alert alert = new Alert(Alert.AlertType.ERROR, "Failed to load view: " + fxml);
            alert.showAndWait();
        }
    }

    @FXML
    public void initialize() {
        showDashboard();
    }

    @FXML public void showDashboard() { changeView("/view/Dashboard.fxml"); }
    @FXML public void showFaculty() { changeView("/view/ManageFaculty.fxml"); }
    @FXML public void showStudents() { changeView("/view/ManageStudent.fxml"); }
    @FXML public void showSubjects() { changeView("/view/ManageSubject.fxml"); }
    @FXML public void showAssign() { changeView("/view/AssignSubject.fxml"); }
    @FXML public void showGrades() { changeView("/view/EncoderGrades.fxml"); }
    @FXML public void showReports() { changeView("/view/Reports.fxml"); }
    
    @FXML
    public void handleLogout() {
        SessionManager.clear();
        try {
            Stage stage = (Stage) contentArea.getScene().getWindow();
            Parent root = FXMLLoader.load(getClass().getResource("/view/Login.fxml"));
            stage.setScene(new Scene(root));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
