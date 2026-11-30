package br.com.g12.validators;

import br.com.g12.exception.StandingsPredictionException;
import br.com.g12.model.StandingsPrediction;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StandingsPredictionValidatorTest {

    private final StandingsPredictionValidator validator = new StandingsPredictionValidator();

    private StandingsPrediction prediction(List<String> g6, List<String> z4) {
        return new StandingsPrediction(null, "brasileirao", 2025, "ricardo", g6, z4, null, new Date(), new Date());
    }

    @Test
    void shouldPassForValidPrediction() {
        assertDoesNotThrow(() -> validator.validate(prediction(
                List.of("a", "b", "c", "d", "e", "f"),
                List.of("g", "h", "i", "j"))));
    }

    @Test
    void shouldFailWhenG6DoesNotHaveSixTeams() {
        StandingsPredictionException ex = assertThrows(StandingsPredictionException.class,
                () -> validator.validate(prediction(List.of("a", "b", "c", "d", "e"), List.of("g", "h", "i", "j"))));
        assertEquals("G6 must contain exactly 6 teams", ex.getMessage());
    }

    @Test
    void shouldFailWhenZ4DoesNotHaveFourTeams() {
        StandingsPredictionException ex = assertThrows(StandingsPredictionException.class,
                () -> validator.validate(prediction(List.of("a", "b", "c", "d", "e", "f"), List.of("g", "h", "i"))));
        assertEquals("Z4 must contain exactly 4 teams", ex.getMessage());
    }

    @Test
    void shouldFailWhenG6HasDuplicates() {
        StandingsPredictionException ex = assertThrows(StandingsPredictionException.class,
                () -> validator.validate(prediction(List.of("a", "a", "c", "d", "e", "f"), List.of("g", "h", "i", "j"))));
        assertEquals("G6 cannot contain duplicated teams", ex.getMessage());
    }

    @Test
    void shouldFailWhenTeamIsInBothGroups() {
        StandingsPredictionException ex = assertThrows(StandingsPredictionException.class,
                () -> validator.validate(prediction(List.of("a", "b", "c", "d", "e", "f"), List.of("f", "h", "i", "j"))));
        assertEquals("A team cannot be in both G6 and Z4", ex.getMessage());
    }

    @Test
    void shouldFailWhenUsernameIsBlank() {
        StandingsPrediction prediction = new StandingsPrediction(null, "brasileirao", 2025, " ",
                List.of("a", "b", "c", "d", "e", "f"), List.of("g", "h", "i", "j"), null, new Date(), new Date());
        StandingsPredictionException ex = assertThrows(StandingsPredictionException.class, () -> validator.validate(prediction));
        assertEquals("Username is required", ex.getMessage());
    }
}
