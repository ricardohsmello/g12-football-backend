package br.com.g12.port;

import br.com.g12.model.PredictionWindow;

import java.util.Optional;

public interface PredictionWindowPort {

    PredictionWindow save(PredictionWindow window);

    Optional<PredictionWindow> findByCompetitionIdAndYear(String competitionId, int year);
}
