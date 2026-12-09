package model;

/**
 * Abstract parent of every merit record (Hierarchy A).
 * Subclasses MUST override calculateMeritPoints() and getTypeLabel() (polymorphism).
 */
public abstract class MeritEntry {
    private String id;
    private String studentId;
    private String title;
    private String date;    // YYYY-MM-DD
    private String status;  // PENDING | APPROVED | REJECTED

    public MeritEntry(String id, String studentId, String title, String date, String status) {
        this.id = id;
        this.studentId = studentId;
        this.title = title;
        this.date = date;
        this.status = status;
    }

    /** Merit points this entry is worth under the simplified demo model (SPEC section 3). */
    public abstract int calculateMeritPoints();

    /** Human-readable type, e.g. "Official UM Event". */
    public abstract String getTypeLabel();

    public String getId() { return id; }
    public String getStudentId() { return studentId; }
    public String getTitle() { return title; }
    public String getDate() { return date; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
