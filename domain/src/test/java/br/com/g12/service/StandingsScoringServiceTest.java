package br.com.g12.service;

import br.com.g12.model.StandingsPrediction;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StandingsScoringServiceTest {

    private final StandingsScoringService service = new StandingsScoringService();

    private StandingsPrediction prediction(List<String> g6, List<String> z4) {
        return new StandingsPrediction("id", "brasileirao", 2025, "ricardo", g6, z4, null, new Date(), new Date());
    }

    @Test
    void shouldAwardFivePerExactPosition() {
        StandingsPrediction prediction = prediction(
                List.of("corinthians", "palmeiras", "santos", "vasco", "flamengo", "fluminense"),
                List.of("sport", "fortaleza", "bahia", "gremio"));

        // G6: positions 1 and 2 right (2 x 5 = 10); Z4: all 4 right (4 x 5 = 20)
        List<String> actualG6 = List.of("corinthians", "palmeiras", "coritiba", "goias", "juventude", "mirassol");
        List<String> actualZ4 = List.of("sport", "fortaleza", "bahia", "gremio");

        assertEquals(30, service.calculate(prediction, actualG6, actualZ4));
    }

    @Test
    void shouldReturnZeroWhenNothingMatches() {
        StandingsPrediction prediction = prediction(
                List.of("a", "b", "c", "d", "e", "f"),
                List.of("g", "h", "i", "j"));

        assertEquals(0, service.calculate(prediction,
                List.of("1", "2", "3", "4", "5", "6"),
                List.of("7", "8", "9", "0")));
    }

    @Test
    void shouldAwardMaxWhenEverythingMatches() {
        StandingsPrediction prediction = prediction(
                List.of("a", "b", "c", "d", "e", "f"),
                List.of("g", "h", "i", "j"));

        // 6 + 4 = 10 exact positions x 5 = 50
        assertEquals(50, service.calculate(prediction,
                List.of("a", "b", "c", "d", "e", "f"),
                List.of("g", "h", "i", "j")));
    }

    @Test
    void shouldBeCaseAndWhitespaceInsensitive() {
        StandingsPrediction prediction = prediction(
                List.of("Corinthians", " Palmeiras ", "Santos", "Vasco", "Flamengo", "Fluminense"),
                List.of("Sport", "Fortaleza", "Bahia", "Gremio"));

        assertEquals(50, service.calculate(prediction,
                List.of("corinthians", "palmeiras", "santos", "vasco", "flamengo", "fluminense"),
                List.of("sport", "fortaleza", "bahia", "gremio")));
    }

    @Test
    void shouldNotAwardG6ForRightTeamInWrongPosition() {
        StandingsPrediction prediction = prediction(
                List.of("a", "b", "c", "d", "e", "f"),
                List.of("w", "x", "y", "z"));

        // G6 same teams shuffled -> no exact position matches; Z4 none match
        assertEquals(0, service.calculate(prediction,
                List.of("f", "e", "d", "c", "b", "a"),
                List.of("g", "h", "i", "j")));
    }

    @Test
    void shouldAwardZ4ByMembershipIgnoringOrder() {
        StandingsPrediction prediction = prediction(
                List.of("1", "2", "3", "4", "5", "6"),   // G6: none match
                List.of("g", "h", "i", "j"));            // Z4: all 4 present, shuffled

        // Z4 scores on membership (order ignored) -> 4 x 5 = 20; G6 -> 0
        assertEquals(20, service.calculate(prediction,
                List.of("a", "b", "c", "d", "e", "f"),
                List.of("j", "i", "h", "g")));
    }

    @Test
    void shouldScoreGuilhermeCaseAsTwentyFive() {
        StandingsPrediction prediction = prediction(
                List.of("Flamengo", "Palmeiras", "Fluminense", "Bahia", "Cruzeiro", "Atlético-MG"),
                List.of("Chapecoense", "Remo", "Internacional", "Mirassol"));

        List<String> officialG6 = List.of("Flamengo", "Palmeiras", "Cruzeiro", "Fluminense", "Athletico-PR", "Bahia");
        List<String> officialZ4 = List.of("Internacional", "Grêmio", "Remo", "Chapecoense");

        // G6: only positions 1 and 2 match -> 10
        // Z4: Chapecoense, Remo, Internacional are in the official group (Mirassol is not) -> 15
        assertEquals(25, service.calculate(prediction, officialG6, officialZ4));
    }
}
