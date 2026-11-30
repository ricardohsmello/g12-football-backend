package br.com.g12.database.mongodb.impl;

import br.com.g12.database.mongodb.StandingsPredictionRepository;
import br.com.g12.entity.StandingsPredictionDocument;
import br.com.g12.model.CompetitionDefaults;
import br.com.g12.model.StandingsPrediction;
import br.com.g12.port.StandingsPredictionPort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class StandingsPredictionPortImpl implements StandingsPredictionPort {

    private final StandingsPredictionRepository repository;

    public StandingsPredictionPortImpl(StandingsPredictionRepository repository) {
        this.repository = repository;
    }

    @Override
    public StandingsPrediction save(StandingsPrediction prediction) {
        StandingsPredictionDocument saved = repository.save(StandingsPredictionDocument.fromModel(prediction));
        return saved.toModel();
    }

    @Override
    public void saveAll(List<StandingsPrediction> predictions) {
        List<StandingsPredictionDocument> documents = predictions.stream()
                .map(StandingsPredictionDocument::fromModel)
                .toList();
        repository.saveAll(documents);
    }

    @Override
    public Optional<StandingsPrediction> findByCompetitionIdAndYearAndUsername(String competitionId, int year, String username) {
        return repository
                .findByCompetitionIdAndYearAndUsername(CompetitionDefaults.competitionIdOrDefault(competitionId), year, username)
                .map(StandingsPredictionDocument::toModel);
    }

    @Override
    public List<StandingsPrediction> findByCompetitionIdAndYear(String competitionId, int year) {
        return repository
                .findByCompetitionIdAndYear(CompetitionDefaults.competitionIdOrDefault(competitionId), year).stream()
                .map(StandingsPredictionDocument::toModel)
                .toList();
    }
}
