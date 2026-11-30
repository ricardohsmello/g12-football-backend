package br.com.g12.database.mongodb;

import br.com.g12.entity.StandingsPredictionDocument;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StandingsPredictionRepository extends MongoRepository<StandingsPredictionDocument, String> {

    Optional<StandingsPredictionDocument> findByCompetitionIdAndYearAndUsername(String competitionId, int year, String username);

    List<StandingsPredictionDocument> findByCompetitionIdAndYear(String competitionId, int year);
}
