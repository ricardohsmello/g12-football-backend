package br.com.g12.response;

import br.com.g12.model.StandingsPrediction;

import java.util.List;

public record StandingsPredictionResponse(
        String id,
        String competitionId,
        int year,
        String username,
        List<String> g6,
        List<String> z4,
        Integer pointsEarned
) {
    public static StandingsPredictionResponse fromModel(StandingsPrediction prediction) {
        return new StandingsPredictionResponse(
                prediction.getId(),
                prediction.getCompetitionId(),
                prediction.getYear(),
                prediction.getUsername(),
                prediction.getG6(),
                prediction.getZ4(),
                prediction.getPointsEarned()
        );
    }
}
