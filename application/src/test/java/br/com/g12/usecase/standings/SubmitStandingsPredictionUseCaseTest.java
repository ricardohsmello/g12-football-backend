package br.com.g12.usecase.standings;

import br.com.g12.exception.StandingsPredictionException;
import br.com.g12.model.PredictionWindow;
import br.com.g12.model.StandingsPrediction;
import br.com.g12.port.PredictionWindowPort;
import br.com.g12.port.StandingsPredictionPort;
import br.com.g12.request.StandingsPredictionRequest;
import br.com.g12.response.StandingsPredictionResponse;
import br.com.g12.validators.StandingsPredictionValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SubmitStandingsPredictionUseCaseTest {

    private StandingsPredictionPort predictionPort;
    private PredictionWindowPort windowPort;
    private SubmitStandingsPredictionUseCase useCase;

    @BeforeEach
    void setup() {
        predictionPort = mock(StandingsPredictionPort.class);
        windowPort = mock(PredictionWindowPort.class);
        useCase = new SubmitStandingsPredictionUseCase(predictionPort, windowPort, new StandingsPredictionValidator());
    }

    private StandingsPredictionRequest request() {
        return new StandingsPredictionRequest("brasileirao", 2025, "ricardo",
                List.of("a", "b", "c", "d", "e", "f"),
                List.of("g", "h", "i", "j"));
    }

    @Test
    void shouldRejectWhenWindowIsClosed() {
        when(windowPort.findByCompetitionIdAndYear(anyString(), anyInt()))
                .thenReturn(Optional.of(new PredictionWindow("w", "brasileirao", 2025, false, null)));

        StandingsPredictionException ex = assertThrows(StandingsPredictionException.class, () -> useCase.execute(request()));
        assertEquals("Prediction window is closed", ex.getMessage());
        verify(predictionPort, never()).save(any());
    }

    @Test
    void shouldRejectWhenNoWindowExists() {
        when(windowPort.findByCompetitionIdAndYear(anyString(), anyInt())).thenReturn(Optional.empty());

        assertThrows(StandingsPredictionException.class, () -> useCase.execute(request()));
        verify(predictionPort, never()).save(any());
    }

    @Test
    void shouldSaveWhenWindowIsOpen() {
        when(windowPort.findByCompetitionIdAndYear(anyString(), anyInt()))
                .thenReturn(Optional.of(new PredictionWindow("w", "brasileirao", 2025, true, null)));
        when(predictionPort.findByCompetitionIdAndYearAndUsername(anyString(), anyInt(), anyString()))
                .thenReturn(Optional.empty());
        when(predictionPort.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        StandingsPredictionResponse response = useCase.execute(request());

        assertEquals("ricardo", response.username());
        assertEquals(List.of("a", "b", "c", "d", "e", "f"), response.g6());
        verify(predictionPort).save(any());
    }

    @Test
    void shouldKeepExistingIdOnUpsert() {
        when(windowPort.findByCompetitionIdAndYear(anyString(), anyInt()))
                .thenReturn(Optional.of(new PredictionWindow("w", "brasileirao", 2025, true, null)));
        when(predictionPort.findByCompetitionIdAndYearAndUsername(anyString(), anyInt(), anyString()))
                .thenReturn(Optional.of(new StandingsPrediction("existing-id", "brasileirao", 2025, "ricardo",
                        List.of("t", "u", "v", "x", "y", "z"), List.of("1", "2", "3", "4"), 10, new Date(), new Date())));
        when(predictionPort.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        StandingsPredictionResponse response = useCase.execute(request());

        assertEquals("existing-id", response.id());
    }
}
