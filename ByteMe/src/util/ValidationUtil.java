package util;

import javafx.scene.control.Alert;

public class ValidationUtil {
    public static boolean isValidEmail(String email) {
        return email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }

    public static void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
    public static String convertToDecimalGrade(double percentage) {
        if (percentage == 0.0) {
            return "INC";
        }
        
        // Round to nearest integer to handle decimals gracefully
        int score = (int) Math.round(percentage);
        
        if (score >= 97 && score <= 100) return "1.00";
        if (score >= 94 && score <= 96)  return "1.25";
        if (score >= 91 && score <= 93)  return "1.50";
        if (score >= 88 && score <= 90)  return "1.75";
        if (score >= 85 && score <= 87)  return "2.00";
        if (score >= 82 && score <= 84)  return "2.25";
        if (score >= 79 && score <= 81)  return "2.50";
        if (score >= 76 && score <= 78)  return "2.75";
        if (score == 75)                 return "3.00";
        if (score >= 65 && score <= 74)  return "5.00";
        
        // Fallback for failing benchmarks below the institutional range criteria
        if (score < 65)                  return "5.00"; 
        
        return String.valueOf(percentage);
    }
}