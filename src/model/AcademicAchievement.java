package model;

/** Academic achievement. extra1 = type (DeansList|Competition), extra2 = level (Faculty|University|National|International). */
public class AcademicAchievement extends MeritEntry {
    private String type;
    private String level;

    public AcademicAchievement(String id, String studentId, String title, String date,
                               String status, String type, String level) {
        super(id, studentId, title, date, status);
        this.type = type;
        this.level = level;
    }

    /** DeansList = 8. Competition by level: Faculty 5, University 8, National 12, International 15. */
    @Override
    public int calculateMeritPoints() {
        if (type.equalsIgnoreCase("DeansList")) return 8;
        if (type.equalsIgnoreCase("Competition")) {
            if (level.equalsIgnoreCase("Faculty")) return 5;
            if (level.equalsIgnoreCase("University")) return 8;
            if (level.equalsIgnoreCase("National")) return 12;
            if (level.equalsIgnoreCase("International")) return 15;
        }
        return 0;
    }

    @Override
    public String getTypeLabel() { return "Academic Achievement"; }

    public String getType() { return type; }
    public String getLevel() { return level; }
}
