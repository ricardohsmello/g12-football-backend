package br.com.g12.database.mongodb.impl;

import br.com.g12.database.mongodb.PredictionWindowRepository;
import br.com.g12.entity.PredictionWindowDocument;
import br.com.g12.model.CompetitionDefaults;
import br.com.g12.model.PredictionWindow;
import br.com.g12.port.PredictionWindowPort;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class PredictionWindowPortImpl implements PredictionWindowPort {

    private final PredictionWindowRepository repository;

    public PredictionWindowPortImpl(PredictionWindowRepository repository) {
        this.repository = repository;
    }

    @Override
    public PredictionWindow save(PredictionWindow window) {
        PredictionWindowDocument saved = repository.save(PredictionWindowDocument.fromModel(window));
        return saved.toModel();
    }

    @Override
    public Optional<PredictionWindow> findByCompetitionIdAndYear(String competitionId, int year) {
        return repository
                .findByCompetitionIdAndYear(CompetitionDefaults.competitionIdOrDefault(competitionId), year)
                .map(PredictionWindowDocument::toModel);
    }
}
