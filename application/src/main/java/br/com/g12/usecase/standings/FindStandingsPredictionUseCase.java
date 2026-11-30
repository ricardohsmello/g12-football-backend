package br.com.g12.usecase.standings;

import br.com.g12.model.CompetitionDefaults;
import br.com.g12.port.StandingsPredictionPort;
import br.com.g12.response.StandingsPredictionResponse;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class FindStandingsPredictionUseCase {

    private final StandingsPredictionPort predictionPort;

    public FindStandingsPredictionUseCase(StandingsPredictionPort predictionPort) {
        this.predictionPort = predictionPort;
    }

    /** The current user's own prediction (for pre-filling the form), empty if none yet. */
    public Optional<StandingsPredictionResponse> findForUser(String competitionId, Integer year, String username) {
        int resolvedYear = year != null ? year : LocalDate.now().getYear();
        return predictionPort
                .findByCompetitionIdAndYearAndUsername(CompetitionDefaults.competitionIdOrDefault(competitionId), resolvedYear, username)
                .map(StandingsPredictionResponse::fromModel);
    }

    /** All predictions for a season (admin/leaderboard view). */
    public List<StandingsPredictionResponse> findAll(String competitionId, Integer year) {
        int resolvedYear = year != null ? year : LocalDate.now().getYear();
        return predictionPort
                .findByCompetitionIdAndYear(CompetitionDefaults.competitionIdOrDefault(competitionId), resolvedYear).stream()
                .map(StandingsPredictionResponse::fromModel)
                .toList();
    }
}
