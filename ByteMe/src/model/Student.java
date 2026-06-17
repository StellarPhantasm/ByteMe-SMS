package model;

public class Student {
    private String id;
    private String firstName;
    private String lastName;
    private int age;
    private String email;
    private String course;
    private String year;
    private String section;

    public Student(String id, String firstName, String lastName, int age, String email, String course, String year, String section) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.age = age;
        this.email = email;
        this.course = course;
        this.year = year;
        this.section = section;
    }

    public String getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getFullName() { return firstName + " " + lastName; }
    public int getAge() { return age; }
    public String getEmail() { return email; }
    public String getCourse() { return course; }
    public String getYear() { return year; }
    public String getSection() { return section; }
    
    public void setId(String id) { this.id = id; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public void setAge(int age) { this.age = age; }
    public void setEmail(String email) { this.email = email; }
    public void setCourse(String course) { this.course = course; }
    public void setYear(String year) { this.year = year; }
    public void setSection(String section) { this.section = section; }
}