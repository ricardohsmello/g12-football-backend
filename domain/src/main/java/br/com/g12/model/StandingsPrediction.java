package br.com.g12.model;

import java.util.Date;
import java.util.List;

/**
 * A season-level prediction where the user orders the top 6 (G6) and bottom 4 (Z4)
 * teams of the final league table. Each team guessed in the exact position is worth
 * {@link StandingsDefaults#POINTS_PER_POSITION} points.
 */
public class StandingsPrediction {

    private String id;
    private String competitionId;
    private int year;
    private String username;
    private List<String> g6;
    private List<String> z4;
    private Integer pointsEarned;
    private Date createdAt;
    private Date updatedAt;

    public StandingsPrediction(String id, String competitionId, int year, String username,
                               List<String> g6, List<String> z4, Integer pointsEarned,
                               Date createdAt, Date updatedAt) {
        this.id = id;
        this.competitionId = CompetitionDefaults.competitionIdOrDefault(competitionId);
        this.year = year;
        this.username = username;
        this.g6 = g6 == null ? List.of() : List.copyOf(g6);
        this.z4 = z4 == null ? List.of() : List.copyOf(z4);
        this.pointsEarned = pointsEarned;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public String getId() { return id; }
    public String getCompetitionId() { return competitionId; }
    public int getYear() { return year; }
    public String getUsername() { return username; }
    public List<String> getG6() { return g6; }
    public List<String> getZ4() { return z4; }
    public Integer getPointsEarned() { return pointsEarned; }
    public Date getCreatedAt() { return createdAt; }
    public Date getUpdatedAt() { return updatedAt; }

    public void setId(String id) { this.id = id; }

    public void setPrediction(List<String> g6, List<String> z4) {
        this.g6 = g6 == null ? List.of() : List.copyOf(g6);
        this.z4 = z4 == null ? List.of() : List.copyOf(z4);
    }

    public void setPointsEarned(Integer pointsEarned) { this.pointsEarned = pointsEarned; }

    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }
}
