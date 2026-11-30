package br.com.g12.usecase.standings;

import br.com.g12.exception.StandingsPredictionException;
import br.com.g12.model.CompetitionDefaults;
import br.com.g12.model.StandingsPrediction;
import br.com.g12.port.StandingsPredictionPort;
import br.com.g12.request.SettleStandingsRequest;
import br.com.g12.response.StandingsSettlementResponse;
import br.com.g12.service.StandingsScoreboardService;
import br.com.g12.service.StandingsScoringService;
import br.com.g12.usecase.AbstractUseCase;
import br.com.g12.validators.StandingsPredictionValidator;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Admin "calcular": scores every prediction against the official final table and feeds the
 * points into the season total scoreboard. Re-executable (idempotent): running it again with
 * the same table changes nothing; correcting the table only applies the difference.
 */
public class SettleStandingsPredictionUseCase extends AbstractUseCase<SettleStandingsRequest> {

    private final StandingsPredictionPort predictionPort;
    private final StandingsScoringService scoringService;
    private final StandingsScoreboardService scoreboardService;
    private final StandingsPredictionValidator validator;

    public SettleStandingsPredictionUseCase(StandingsPredictionPort predictionPort,
                                            StandingsScoringService scoringService,
                                            StandingsScoreboardService scoreboardService,
                                            StandingsPredictionValidator validator) {
        this.predictionPort = predictionPort;
        this.scoringService = scoringService;
        this.scoreboardService = scoreboardService;
        this.validator = validator;
    }

    public StandingsSettlementResponse execute(SettleStandingsRequest request) {
        logInput(request);

        try {
            String competitionId = CompetitionDefaults.competitionIdOrDefault(request.competitionId());
            int year = request.year() != null ? request.year() : LocalDate.now().getYear();

            validator.validateOfficialTable(request.g6(), request.z4());

            List<StandingsPrediction> predictions = predictionPort.findByCompetitionIdAndYear(competitionId, year);

            if (predictions.isEmpty()) {
                log.info("No standings predictions found for competition {} and year {}. Nothing to settle.", competitionId, year);
                return new StandingsSettlementResponse(competitionId, year, request.g6(), request.z4(), 0, List.of());
            }

            Map<String, Integer> deltaByUser = new LinkedHashMap<>();
            Date now = new Date();

            for (StandingsPrediction prediction : predictions) {
                int newPoints = scoringService.calculate(prediction, request.g6(), request.z4());
                int previousPoints = prediction.getPointsEarned() == null ? 0 : prediction.getPointsEarned();

                deltaByUser.merge(prediction.getUsername(), newPoints - previousPoints, Integer::sum);

                prediction.setPointsEarned(newPoints);
                prediction.setUpdatedAt(now);
            }

            predictionPort.saveAll(predictions);
            scoreboardService.applyDeltas(competitionId, year, deltaByUser);

            List<StandingsSettlementResponse.UserStandingsPoints> results = predictions.stream()
                    .map(p -> new StandingsSettlementResponse.UserStandingsPoints(p.getUsername(), p.getPointsEarned()))
                    .sorted(Comparator.comparingInt(StandingsSettlementResponse.UserStandingsPoints::pointsEarned).reversed())
                    .toList();

            logSuccess();
            return new StandingsSettlementResponse(competitionId, year, request.g6(), request.z4(), predictions.size(), results);

        } catch (StandingsPredictionException e) {
            logError(e);
            throw e;
        }
    }
}
