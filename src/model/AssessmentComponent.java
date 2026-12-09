package model;

/** One carry-mark component of a subject, e.g. Midterm:20. score = -1 means not yet scored. */
public class AssessmentComponent {
    private String name;
    private int weight;
    private double score;

    public AssessmentComponent(String name, int weight, double score) {
        this.name = name;
        this.weight = weight;
        this.score = score;
    }

    public boolean isScored() { return score >= 0; }

    public String getName() { return name; }
    public int getWeight() { return weight; }
    public double getScore() { return score; }
    public void setScore(double score) { this.score = score; }
}
