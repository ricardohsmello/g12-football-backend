package br.com.g12.model;

import java.util.Date;

/**
 * Controls whether users are allowed to submit/change their {@link StandingsPrediction}.
 * The admin opens it before the season and closes it once predictions should be locked.
 * A {@code closeAt} deadline (optional) closes the window automatically.
 */
public class PredictionWindow {

    private String id;
    private String competitionId;
    private int year;
    private boolean open;
    private Date closeAt;

    public PredictionWindow(String id, String competitionId, int year, boolean open, Date closeAt) {
        this.id = id;
        this.competitionId = CompetitionDefaults.competitionIdOrDefault(competitionId);
        this.year = year;
        this.open = open;
        this.closeAt = closeAt;
    }

    public String getId() { return id; }
    public String getCompetitionId() { return competitionId; }
    public int getYear() { return year; }
    public boolean isOpen() { return open; }
    public Date getCloseAt() { return closeAt; }

    /** True when submissions are currently accepted (open flag set and deadline not passed). */
    public boolean acceptsSubmissions() {
        if (!open) {
            return false;
        }
        return closeAt == null || !new Date().after(closeAt);
    }

    public static PredictionWindow closed(String competitionId, int year) {
        return new PredictionWindow(null, competitionId, year, false, null);
    }
}
