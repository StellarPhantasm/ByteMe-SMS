package model;

public class Grade {
    private String subjectCode;
    private String subjectName;
    private double score;
    private String equivalent;
    private String status;

    public Grade(String subjectCode, String subjectName, double score, String equivalent, String status) {
        this.subjectCode = subjectCode;
        this.subjectName = subjectName;
        this.score = score;
        this.equivalent = equivalent;
        this.status = status;
    }

    public String getSubjectCode() { return subjectCode; }
    public String getSubjectName() { return subjectName; }
    public double getScore() { return score; }
    public void setScore(double score) { this.score = score; }
    public String getEquivalent() { return equivalent; }
    public void setEquivalent(String equivalent) { this.equivalent = equivalent; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
