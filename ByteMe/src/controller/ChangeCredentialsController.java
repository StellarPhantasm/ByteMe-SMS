package controller;

import dao.UserDAO;
import database.DBConnection;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import util.SessionManager;
import util.ValidationUtil;
import util.HashUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ChangeCredentialsController {

    @FXML private TextField txtNewUsername;
    @FXML private PasswordField txtOldPassword;
    @FXML private PasswordField txtNewPassword;
    @FXML private PasswordField txtConfirmPassword;

    private final UserDAO userDAO = new UserDAO();

    @FXML
    public void handleChangeCredentials() {
        String currentUsername = SessionManager.getUsername();
        String newUsername = txtNewUsername.getText().trim();
        String oldPass = txtOldPassword.getText();
        String newPass = txtNewPassword.getText();
        String confirmPass = txtConfirmPassword.getText();

        // 1️ Session check
        if (currentUsername == null || currentUsername.isEmpty()) {
            ValidationUtil.showAlert(Alert.AlertType.ERROR, "Session Error", "No active user session detected.");
            return;
        }

        // 2️ Empty field validation
        if (oldPass.isEmpty()) {
            ValidationUtil.showAlert(Alert.AlertType.ERROR, "Blank Input", "Please enter your current password.");
            return;
        }

        // 3️ Verify old password
        String verifyQuery = "SELECT password FROM users WHERE username = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(verifyQuery)) {

            ps.setString(1, currentUsername);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String dbPassword = rs.getString("password");
                    // Compare hash of entered old password with stored hash
                    if (!dbPassword.equals(HashUtil.hashPassword(oldPass))) {
                        ValidationUtil.showAlert(Alert.AlertType.ERROR, "Authentication Failure", "Incorrect current password.");
                        return;
                    }
                } else {
                    ValidationUtil.showAlert(Alert.AlertType.ERROR, "User Not Found", "Your account could not be located.");
                    return;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            ValidationUtil.showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to verify credentials.");
            return;
        }

        // 4️ Username uniqueness check
        if (!newUsername.isEmpty() && !newUsername.equals(currentUsername)) {
            if (userDAO.usernameExists(newUsername)) {
                ValidationUtil.showAlert(Alert.AlertType.ERROR, "Duplicate Username", "That username is already taken.");
                return;
            }
        }

        // 5️ Password confirmation check
        if (!newPass.isEmpty() && !newPass.equals(confirmPass)) {
            ValidationUtil.showAlert(Alert.AlertType.ERROR, "Mismatch Error", "New password and confirmation do not match.");
            return;
        }

        // 6️ Perform updates
        boolean updated = userDAO.updateCredentials(currentUsername, newUsername, newPass);
        if (updated) {
            if (!newUsername.isEmpty()) {
                SessionManager.setUsername(newUsername); // update session
            }
            ValidationUtil.showAlert(Alert.AlertType.INFORMATION, "Success", "Your credentials have been updated successfully!");
            handleCancel();
        } else {
            ValidationUtil.showAlert(Alert.AlertType.ERROR, "Execution Error", "Could not update credentials.");
        }
    }

    @FXML
    public void handleCancel() {
        Stage stage = (Stage) txtOldPassword.getScene().getWindow();
        if (stage != null) stage.close();
    }
}
