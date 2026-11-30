package br.com.g12.database.mongodb;

import br.com.g12.entity.PredictionWindowDocument;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PredictionWindowRepository extends MongoRepository<PredictionWindowDocument, String> {

    Optional<PredictionWindowDocument> findByCompetitionIdAndYear(String competitionId, int year);
}
