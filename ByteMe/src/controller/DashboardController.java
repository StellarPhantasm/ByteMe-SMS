package controller;

import database.DBConnection;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import util.SessionManager;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class DashboardController {
    @FXML private Label lblStudents, lblProfessors, lblSubjects;

    @FXML
    public void initialize() {
        updateMetrics();
    }

    private void updateMetrics() {
        try (Connection conn = DBConnection.getConnection(); Statement stmt = conn.createStatement()) {
            ResultSet rs1 = stmt.executeQuery("SELECT COUNT(*) FROM students");
            if (rs1.next()) lblStudents.setText(String.valueOf(rs1.getInt(1)));
            ResultSet rs2 = stmt.executeQuery("SELECT COUNT(*) FROM faculty");
            if (rs2.next()) lblProfessors.setText(String.valueOf(rs2.getInt(1)));
            ResultSet rs3 = stmt.executeQuery("SELECT COUNT(*) FROM subjects");
            if (rs3.next()) lblSubjects.setText(String.valueOf(rs3.getInt(1)));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}