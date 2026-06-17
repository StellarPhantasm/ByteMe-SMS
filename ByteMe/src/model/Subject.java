package model;

public class Subject {
    private String code;
    private String name;
    private String day;
    private String startTime;
    private String endTime;
    private String room;
    private String professorId; // changed from int to String
    private String professorName;

    public Subject(String code, String name, String day, String startTime, String endTime, String room, String professorId, String professorName) {
        this.code = code;
        this.name = name;
        this.day = day;
        this.startTime = startTime;
        this.endTime = endTime;
        this.room = room;
        this.professorId = professorId;
        this.professorName = professorName;
    }

    public String getCode() { return code; }
    public String getName() { return name; }
    public String getDay() { return day; }
    public String getStartTime() { return startTime; }
    public String getEndTime() { return endTime; }
    public String getRoom() { return room; }
    public String getProfessorId() { return professorId; }
    public String getProfessorName() { return professorName; }
    
    public void setCode(String code) { this.code = code; }
    public void setName(String name) { this.name = name; }
    public void setDay(String day) { this.day = day; }
    public void setStartTime(String startTime) { this.startTime = startTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }
    public void setRoom(String room) { this.room = room; }
    public void setProfessorId(String professorId) { this.professorId = professorId; }
    public void setProfessorName(String professorName) { this.professorName = professorName; }
}
