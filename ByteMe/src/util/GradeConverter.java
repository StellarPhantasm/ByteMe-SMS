package util;

public class GradeConverter {
    public static String getEquivalent(double percentage) {
        if (percentage >= 97) return "1.00";
        if (percentage >= 94) return "1.25";
        if (percentage >= 91) return "1.50";
        if (percentage >= 88) return "1.75";
        if (percentage >= 85) return "2.00";
        if (percentage >= 82) return "2.25";
        if (percentage >= 79) return "2.50";
        if (percentage >= 76) return "2.75";
        if (percentage >= 75) return "3.00";
        return "5.00";
    }

    public static String getStatus(String equivalent) {
        if (equivalent == null || equivalent.isEmpty()) return "INC";
        if (equivalent.equals("5.00")) return "F";
        return "P";
    }
}