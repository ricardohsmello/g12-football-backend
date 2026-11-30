package br.com.g12.request;

import br.com.g12.model.StandingsPrediction;

import java.util.Date;
import java.util.List;

public record StandingsPredictionRequest(
        String competitionId,
        Integer year,
        String username,
        List<String> g6,
        List<String> z4
) {
    public StandingsPrediction toModel(int resolvedYear) {
        Date now = new Date();
        return new StandingsPrediction(null, competitionId, resolvedYear, username, g6, z4, null, now, now);
    }
}
