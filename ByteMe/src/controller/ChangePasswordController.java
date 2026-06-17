package controller;

import dao.UserDAO;
import database.DBConnection;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.stage.Stage;
import util.SessionManager;
import util.ValidationUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ChangePasswordController {
    // These FXIDs now match the three input fields in ChangePassword.fxml perfectly
    @FXML private PasswordField txtOldPassword;
    @FXML private PasswordField txtNewPassword;
    @FXML private PasswordField txtConfirmPassword;

    private final UserDAO userDAO = new UserDAO();

    @FXML
    public void handleChangePassword() {
        String username = SessionManager.getUsername();
        String oldPass = txtOldPassword.getText();
        String newPass = txtNewPassword.getText();
        String confirmPass = txtConfirmPassword.getText();

        // 1. Session Safeguard Check
        if (username == null || username.isEmpty()) {
            ValidationUtil.showAlert(Alert.AlertType.ERROR, "Session Error", "No active user session detected.");
            return;
        }

        // 2. Empty Field Validation
        if (oldPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
            ValidationUtil.showAlert(Alert.AlertType.ERROR, "Blank Input", "Please fill out all fields.");
            return;
        }

        // 3. New Passwords Match Validation
        if (!newPass.equals(confirmPass)) {
            ValidationUtil.showAlert(Alert.AlertType.ERROR, "Mismatch Error", "Your new password and confirmation password do not match.");
            return;
        }

        // 4. Verify Old Password against Database Records
        String verifyQuery = "SELECT password FROM users WHERE username = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(verifyQuery)) {
            
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String dbPassword = rs.getString("password");
                    if (!dbPassword.equals(oldPass)) {
                        ValidationUtil.showAlert(Alert.AlertType.ERROR, "Authentication Failure", "The old password you entered is incorrect.");
                        return;
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            ValidationUtil.showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to verify existing password credentials.");
            return;
        }

        // 5. Update the Database using your UserDAO component
        if (userDAO.changePassword(username, newPass)) {
            ValidationUtil.showAlert(Alert.AlertType.INFORMATION, "Success", "Password updated successfully!");
            handleCancel(); // Close the modal window cleanly
        } else {
            ValidationUtil.showAlert(Alert.AlertType.ERROR, "Execution Error", "Could not update the password in the system registry.");
        }
    }

    @FXML
    public void handleCancel() {
        // Obtains the modal layout stage context anchor and shuts it down safely
        Stage stage = (Stage) txtOldPassword.getScene().getWindow();
        if (stage != null) {
            stage.close();
        }
    }
}