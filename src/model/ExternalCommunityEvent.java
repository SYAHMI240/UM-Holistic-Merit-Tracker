package model;

/** External community event. extra1 = hours, extra2 = organisation. */
public class ExternalCommunityEvent extends MeritEntry {
    private double hours;
    private String organisation;

    public ExternalCommunityEvent(String id, String studentId, String title, String date,
                                  String status, double hours, String organisation) {
        super(id, studentId, title, date, status);
        this.hours = hours;
        this.organisation = organisation;
    }

    /** 1 point per 2 hours, capped at 10. */
    @Override
    public int calculateMeritPoints() {
        int points = (int) (hours / 2);
        if (points > 10) points = 10;
        return points;
    }

    @Override
    public String getTypeLabel() { return "External Community Event"; }

    public double getHours() { return hours; }
    public String getOrganisation() { return organisation; }
}
