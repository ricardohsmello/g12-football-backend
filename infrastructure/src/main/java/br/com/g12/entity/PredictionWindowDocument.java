package br.com.g12.entity;

import br.com.g12.model.PredictionWindow;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Document(collection = "prediction_window")
@CompoundIndex(name = "competitionAndYear", def = "{'competitionId': 1, 'year': 1}", unique = true)
public class PredictionWindowDocument {

    @Id
    private String id;
    private String competitionId;
    private int year;
    private boolean open;
    private Date closeAt;

    public PredictionWindowDocument() {
    }

    public PredictionWindowDocument(String id, String competitionId, int year, boolean open, Date closeAt) {
        this.id = id;
        this.competitionId = competitionId;
        this.year = year;
        this.open = open;
        this.closeAt = closeAt;
    }

    public static PredictionWindowDocument fromModel(PredictionWindow window) {
        return new PredictionWindowDocument(
                window.getId(),
                window.getCompetitionId(),
                window.getYear(),
                window.isOpen(),
                window.getCloseAt()
        );
    }

    public PredictionWindow toModel() {
        return new PredictionWindow(id, competitionId, year, open, closeAt);
    }

    public String getId() {
        return id;
    }
}
