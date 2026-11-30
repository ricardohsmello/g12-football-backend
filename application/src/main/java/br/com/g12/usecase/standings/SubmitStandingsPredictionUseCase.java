package br.com.g12.usecase.standings;

import br.com.g12.exception.StandingsPredictionException;
import br.com.g12.model.PredictionWindow;
import br.com.g12.model.StandingsPrediction;
import br.com.g12.port.PredictionWindowPort;
import br.com.g12.port.StandingsPredictionPort;
import br.com.g12.request.StandingsPredictionRequest;
import br.com.g12.response.StandingsPredictionResponse;
import br.com.g12.usecase.AbstractUseCase;
import br.com.g12.validators.StandingsPredictionValidator;

import java.time.LocalDate;
import java.util.Date;
import java.util.Optional;

public class SubmitStandingsPredictionUseCase extends AbstractUseCase<StandingsPredictionRequest> {

    private final StandingsPredictionPort predictionPort;
    private final PredictionWindowPort windowPort;
    private final StandingsPredictionValidator validator;

    public SubmitStandingsPredictionUseCase(StandingsPredictionPort predictionPort,
                                            PredictionWindowPort windowPort,
                                            StandingsPredictionValidator validator) {
        this.predictionPort = predictionPort;
        this.windowPort = windowPort;
        this.validator = validator;
    }

    public StandingsPredictionResponse execute(StandingsPredictionRequest request) {
        logInput(request);

        try {
            int year = request.year() != null ? request.year() : LocalDate.now().getYear();
            StandingsPrediction prediction = request.toModel(year);

            validator.validate(prediction);
            ensureWindowOpen(prediction.getCompetitionId(), year);

            Optional<StandingsPrediction> existing = predictionPort.findByCompetitionIdAndYearAndUsername(
                    prediction.getCompetitionId(), year, prediction.getUsername());

            existing.ifPresent(current -> {
                prediction.setId(current.getId());
                prediction.setCreatedAt(current.getCreatedAt());
                prediction.setUpdatedAt(new Date());
            });

            StandingsPrediction saved = predictionPort.save(prediction);
            logSuccess();
            return StandingsPredictionResponse.fromModel(saved);

        } catch (StandingsPredictionException e) {
            logError(e);
            throw e;
        }
    }

    private void ensureWindowOpen(String competitionId, int year) {
        PredictionWindow window = windowPort.findByCompetitionIdAndYear(competitionId, year)
                .orElseGet(() -> PredictionWindow.closed(competitionId, year));

        if (!window.acceptsSubmissions()) {
            throw new StandingsPredictionException("Prediction window is closed");
        }
    }
}
