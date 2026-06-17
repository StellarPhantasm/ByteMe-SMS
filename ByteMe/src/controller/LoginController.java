package controller;

import dao.UserDAO;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import util.SessionManager;
import util.ValidationUtil;

public class LoginController {
    @FXML private VBox loginForm;
    @FXML private Label lblRole;
    @FXML private TextField txtUser;
    @FXML private PasswordField txtPass;

    private String currentSelectedRole = "";
    private final UserDAO userDAO = new UserDAO();

    @FXML
    public void showFacultyLogin() {
        currentSelectedRole = "FACULTY";
        lblRole.setText("Faculty/Admin Mode");
        loginForm.setVisible(true);
    }

    @FXML
    public void showStudentLogin() {
        currentSelectedRole = "STUDENT";
        lblRole.setText("Student Mode");
        loginForm.setVisible(true);
    }

    @FXML
    public void handleLogin() {
        String username = txtUser.getText();
        String password = txtPass.getText();

        if (username.isEmpty() || password.isEmpty()) {
            ValidationUtil.showAlert(Alert.AlertType.ERROR, "Error", "Please fill out all fields.");
            return;
        }

        if (userDAO.validateLogin(username, password, currentSelectedRole)) {
            SessionManager.startSession(username, currentSelectedRole);
            try {
                String fxmlFile = currentSelectedRole.equals("FACULTY")
                        ? "/view/MainLayout.fxml"
                        : "/view/StudentDashboard.fxml";

                Stage stage = (Stage) txtUser.getScene().getWindow();
                Parent root = FXMLLoader.load(getClass().getResource(fxmlFile));
                Scene scene = new Scene(root);

                stage.setScene(scene);

                // Force maximize and center
                stage.setMaximized(false);
                stage.setMaximized(true);
                stage.centerOnScreen();

                stage.show();
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            ValidationUtil.showAlert(Alert.AlertType.ERROR, "Failed", "Invalid Credentials.");
        }
    }
}