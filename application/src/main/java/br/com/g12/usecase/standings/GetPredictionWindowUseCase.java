package br.com.g12.usecase.standings;

import br.com.g12.model.CompetitionDefaults;
import br.com.g12.model.PredictionWindow;
import br.com.g12.port.PredictionWindowPort;
import br.com.g12.response.PredictionWindowResponse;

import java.time.LocalDate;

public class GetPredictionWindowUseCase {

    private final PredictionWindowPort windowPort;

    public GetPredictionWindowUseCase(PredictionWindowPort windowPort) {
        this.windowPort = windowPort;
    }

    public PredictionWindowResponse execute(String competitionId, Integer year) {
        String resolvedCompetitionId = CompetitionDefaults.competitionIdOrDefault(competitionId);
        int resolvedYear = year != null ? year : LocalDate.now().getYear();

        PredictionWindow window = windowPort.findByCompetitionIdAndYear(resolvedCompetitionId, resolvedYear)
                .orElseGet(() -> PredictionWindow.closed(resolvedCompetitionId, resolvedYear));

        return PredictionWindowResponse.fromModel(window);
    }
}
