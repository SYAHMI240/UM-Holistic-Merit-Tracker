package model;

/** Official UM event. extra1 = role (Participant|AJK), extra2 = level (Faculty|University|National). */
public class OfficialUMEvent extends MeritEntry {
    private String role;
    private String level;

    public OfficialUMEvent(String id, String studentId, String title, String date,
                           String status, String role, String level) {
        super(id, studentId, title, date, status);
        this.role = role;
        this.level = level;
    }

    /** Role base (Participant 3, AJK 6) + level bonus (Faculty 0, University 2, National 4). */
    @Override
    public int calculateMeritPoints() {
        int base = 0;
        if (role.equalsIgnoreCase("Participant")) base = 3;
        else if (role.equalsIgnoreCase("AJK")) base = 6;

        int bonus = 0;
        if (level.equalsIgnoreCase("University")) bonus = 2;
        else if (level.equalsIgnoreCase("National")) bonus = 4;

        return base + bonus;
    }

    @Override
    public String getTypeLabel() { return "Official UM Event"; }

    public String getRole() { return role; }
    public String getLevel() { return level; }
}
