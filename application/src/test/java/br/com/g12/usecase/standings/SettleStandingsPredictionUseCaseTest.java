package br.com.g12.usecase.standings;

import br.com.g12.model.Scoreboard;
import br.com.g12.model.StandingsPrediction;
import br.com.g12.port.ScoreboardPort;
import br.com.g12.port.StandingsPredictionPort;
import br.com.g12.request.SettleStandingsRequest;
import br.com.g12.response.StandingsSettlementResponse;
import br.com.g12.service.StandingsScoreboardService;
import br.com.g12.service.StandingsScoringService;
import br.com.g12.validators.StandingsPredictionValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SettleStandingsPredictionUseCaseTest {

    private StandingsPredictionPort predictionPort;
    private ScoreboardPort scoreboardPort;
    private SettleStandingsPredictionUseCase useCase;

    @BeforeEach
    void setup() {
        predictionPort = mock(StandingsPredictionPort.class);
        scoreboardPort = mock(ScoreboardPort.class);

        useCase = new SettleStandingsPredictionUseCase(
                predictionPort,
                new StandingsScoringService(),
                new StandingsScoreboardService(scoreboardPort),
                new StandingsPredictionValidator());
    }

    private SettleStandingsRequest request() {
        return new SettleStandingsRequest("brasileirao", 2025,
                List.of("a", "b", "c", "d", "e", "f"),
                List.of("g", "h", "i", "j"));
    }

    @Test
    void shouldScorePredictionsAndFeedTotalScoreboard() {
        StandingsPrediction ricardo = new StandingsPrediction("p1", "brasileirao", 2025, "ricardo",
                List.of("a", "b", "c", "d", "e", "f"),   // 6 right in G6 -> 30
                List.of("w", "x", "y", "z"),             // 0 right in Z4
                null, new Date(), new Date());

        when(predictionPort.findByCompetitionIdAndYear(eq("brasileirao"), eq(2025)))
                .thenReturn(new ArrayList<>(List.of(ricardo)));
        when(scoreboardPort.findByCompetitionIdAndRoundAndYearAndUsernames(eq("brasileirao"), eq(0), eq(2025), anyList()))
                .thenReturn(List.of());

        StandingsSettlementResponse response = useCase.execute(request());

        assertEquals(30, ricardo.getPointsEarned());
        assertEquals(1, response.predictionsScored());
        assertEquals(30, response.results().getFirst().pointsEarned());

        ArgumentCaptor<List<Scoreboard>> captor = ArgumentCaptor.forClass(List.class);
        verify(scoreboardPort).saveAll(captor.capture());
        assertEquals(30, captor.getValue().getFirst().points());
    }

    @Test
    void shouldBeIdempotentWhenRerunWithSameTable() {
        StandingsPrediction ricardo = new StandingsPrediction("p1", "brasileirao", 2025, "ricardo",
                List.of("a", "b", "c", "d", "e", "f"),
                List.of("w", "x", "y", "z"),
                null, new Date(), new Date());

        // same mutable instance returned on both runs, so pointsEarned persists between them
        List<StandingsPrediction> predictions = new ArrayList<>(List.of(ricardo));
        when(predictionPort.findByCompetitionIdAndYear(any(), anyInt())).thenReturn(predictions);
        when(scoreboardPort.findByCompetitionIdAndRoundAndYearAndUsernames(any(), eq(0), anyInt(), anyList()))
                .thenReturn(List.of());

        useCase.execute(request());
        useCase.execute(request());

        // first run applies delta +30; second run computes delta 0, so no further scoreboard write
        verify(scoreboardPort, times(1)).saveAll(any());
        assertEquals(30, ricardo.getPointsEarned());
    }

    @Test
    void shouldApplyOnlyTheDifferenceWhenTableIsCorrected() {
        StandingsPrediction ricardo = new StandingsPrediction("p1", "brasileirao", 2025, "ricardo",
                List.of("a", "b", "c", "d", "e", "f"),
                List.of("g", "h", "i", "j"),
                null, new Date(), new Date());

        List<StandingsPrediction> predictions = new ArrayList<>(List.of(ricardo));
        when(predictionPort.findByCompetitionIdAndYear(any(), anyInt())).thenReturn(predictions);
        when(scoreboardPort.findByCompetitionIdAndRoundAndYearAndUsernames(any(), eq(0), anyInt(), anyList()))
                .thenReturn(List.of());

        // first table: only G6 matches -> 30
        useCase.execute(new SettleStandingsRequest("brasileirao", 2025,
                List.of("a", "b", "c", "d", "e", "f"), List.of("1", "2", "3", "4")));
        assertEquals(30, ricardo.getPointsEarned());

        // corrected table: both groups match -> 50, delta should be +20
        useCase.execute(new SettleStandingsRequest("brasileirao", 2025,
                List.of("a", "b", "c", "d", "e", "f"), List.of("g", "h", "i", "j")));
        assertEquals(50, ricardo.getPointsEarned());

        ArgumentCaptor<List<Scoreboard>> captor = ArgumentCaptor.forClass(List.class);
        verify(scoreboardPort, times(2)).saveAll(captor.capture());
        assertEquals(30, captor.getAllValues().get(0).getFirst().points());
        assertEquals(20, captor.getAllValues().get(1).getFirst().points()); // delta, base was empty both times
    }
}
