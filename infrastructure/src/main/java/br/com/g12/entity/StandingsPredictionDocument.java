package br.com.g12.entity;

import br.com.g12.model.StandingsPrediction;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;
import java.util.List;

@Document(collection = "standings_prediction")
@CompoundIndex(name = "competitionYearAndUsername", def = "{'competitionId': 1, 'year': 1, 'username': 1}", unique = true)
public class StandingsPredictionDocument {

    @Id
    private String id;
    private String competitionId;
    private int year;
    private String username;
    private List<String> g6;
    private List<String> z4;
    private Integer pointsEarned;
    private Date createdAt;
    private Date updatedAt;

    public StandingsPredictionDocument() {
    }

    public StandingsPredictionDocument(String id, String competitionId, int year, String username,
                                       List<String> g6, List<String> z4, Integer pointsEarned,
                                       Date createdAt, Date updatedAt) {
        this.id = id;
        this.competitionId = competitionId;
        this.year = year;
        this.username = username;
        this.g6 = g6;
        this.z4 = z4;
        this.pointsEarned = pointsEarned;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static StandingsPredictionDocument fromModel(StandingsPrediction prediction) {
        return new StandingsPredictionDocument(
                prediction.getId(),
                prediction.getCompetitionId(),
                prediction.getYear(),
                prediction.getUsername(),
                prediction.getG6(),
                prediction.getZ4(),
                prediction.getPointsEarned(),
                prediction.getCreatedAt(),
                prediction.getUpdatedAt()
        );
    }

    public StandingsPrediction toModel() {
        return new StandingsPrediction(id, competitionId, year, username, g6, z4, pointsEarned, createdAt, updatedAt);
    }

    public String getId() {
        return id;
    }
}
