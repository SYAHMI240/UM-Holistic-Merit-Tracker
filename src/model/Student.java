package model;

/** Student account: logs merit, uses AI, tracks subjects and CGPA. */
public class Student extends User {
    public Student(String id, String name, String password) {
        super(id, name, password);
    }

    @Override
    public String[] getMenuOptions() {
        return new String[] { "Koko & Holistic Merit", "Academic & CGPA" };
    }

    @Override
    public String getRole() {
        return "STUDENT";
    }
}
