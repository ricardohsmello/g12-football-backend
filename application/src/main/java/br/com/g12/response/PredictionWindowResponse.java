package br.com.g12.response;

import br.com.g12.model.PredictionWindow;

import java.util.Date;

public record PredictionWindowResponse(
        String competitionId,
        int year,
        boolean open,
        Date closeAt,
        boolean acceptingSubmissions
) {
    public static PredictionWindowResponse fromModel(PredictionWindow window) {
        return new PredictionWindowResponse(
                window.getCompetitionId(),
                window.getYear(),
                window.isOpen(),
                window.getCloseAt(),
                window.acceptsSubmissions()
        );
    }
}
