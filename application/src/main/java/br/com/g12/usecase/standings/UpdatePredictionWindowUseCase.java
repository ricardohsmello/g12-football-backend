package br.com.g12.usecase.standings;

import br.com.g12.model.CompetitionDefaults;
import br.com.g12.model.PredictionWindow;
import br.com.g12.port.PredictionWindowPort;
import br.com.g12.request.PredictionWindowRequest;
import br.com.g12.response.PredictionWindowResponse;
import br.com.g12.usecase.AbstractUseCase;

import java.time.LocalDate;
import java.util.Optional;

public class UpdatePredictionWindowUseCase extends AbstractUseCase<PredictionWindowRequest> {

    private final PredictionWindowPort windowPort;

    public UpdatePredictionWindowUseCase(PredictionWindowPort windowPort) {
        this.windowPort = windowPort;
    }

    public PredictionWindowResponse execute(PredictionWindowRequest request) {
        logInput(request);

        String competitionId = CompetitionDefaults.competitionIdOrDefault(request.competitionId());
        int year = request.year() != null ? request.year() : LocalDate.now().getYear();

        Optional<PredictionWindow> existing = windowPort.findByCompetitionIdAndYear(competitionId, year);
        String id = existing.map(PredictionWindow::getId).orElse(null);

        PredictionWindow window = new PredictionWindow(id, competitionId, year, request.open(), request.closeAt());
        PredictionWindow saved = windowPort.save(window);

        logSuccess();
        return PredictionWindowResponse.fromModel(saved);
    }
}
