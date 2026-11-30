package br.com.g12.port;

import br.com.g12.model.StandingsPrediction;

import java.util.List;
import java.util.Optional;

public interface StandingsPredictionPort {

    StandingsPrediction save(StandingsPrediction prediction);

    void saveAll(List<StandingsPrediction> predictions);

    Optional<StandingsPrediction> findByCompetitionIdAndYearAndUsername(String competitionId, int year, String username);

    List<StandingsPrediction> findByCompetitionIdAndYear(String competitionId, int year);
}
