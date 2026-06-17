package model;

public class Faculty {
    private String id;
    private String firstName;
    private String lastName;
    private int age;
    private String email;
    private int subjectsAssigned;
    private int maxSlots = 3; // configurable

    public Faculty(String id, String firstName, String lastName, int age, String email, int subjectsAssigned) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.age = age;
        this.email = email;
        this.subjectsAssigned = subjectsAssigned;
    }

    public String getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public int getAge() { return age; }
    public String getEmail() { return email; }
    public int getSubjectsAssigned() { return subjectsAssigned; }
    public int getRemainingSlots() { return maxSlots - subjectsAssigned; }
    public String getFullName() { return firstName + " " + lastName; }

    public void setFirstName(String firstName) { this.firstName = firstName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public void setAge(int age) { this.age = age; }
    public void setEmail(String email) { this.email = email; }

    // Optional: setters if you want mutability
    public void assignSubject() {
        if (subjectsAssigned < maxSlots) {
            subjectsAssigned++;
        } else {
            throw new IllegalStateException("No remaining slots");
        }
    }
}
