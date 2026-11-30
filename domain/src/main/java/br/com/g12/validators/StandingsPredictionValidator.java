package br.com.g12.validators;

import br.com.g12.exception.StandingsPredictionException;
import br.com.g12.model.StandingsDefaults;
import br.com.g12.model.StandingsPrediction;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class StandingsPredictionValidator {

    public void validate(StandingsPrediction prediction) {
        if (prediction == null) {
            throw new StandingsPredictionException("Prediction must be provided");
        }

        if (prediction.getUsername() == null || prediction.getUsername().isBlank()) {
            throw new StandingsPredictionException("Username is required");
        }

        if (prediction.getYear() < 2000) {
            throw new StandingsPredictionException("A valid year is required");
        }

        validateOfficialTable(prediction.getG6(), prediction.getZ4());
    }

    /** Validates the official final table entered by the admin at settlement time. */
    public void validateOfficialTable(List<String> g6, List<String> z4) {
        validateGroup("G6", g6, StandingsDefaults.G_POSITIONS);
        validateGroup("Z4", z4, StandingsDefaults.Z_POSITIONS);
        validateNoOverlap(g6, z4);
    }

    private void validateGroup(String group, List<String> teams, int expectedSize) {
        if (teams == null || teams.size() != expectedSize) {
            throw new StandingsPredictionException(group + " must contain exactly " + expectedSize + " teams");
        }

        List<String> normalized = normalize(teams);

        if (normalized.stream().anyMatch(String::isBlank)) {
            throw new StandingsPredictionException(group + " cannot contain blank teams");
        }

        long distinct = normalized.stream().distinct().count();
        if (distinct != normalized.size()) {
            throw new StandingsPredictionException(group + " cannot contain duplicated teams");
        }
    }

    private void validateNoOverlap(List<String> g6, List<String> z4) {
        List<String> g6Normalized = normalize(g6);
        List<String> z4Normalized = normalize(z4);

        boolean overlap = g6Normalized.stream().anyMatch(z4Normalized::contains);
        if (overlap) {
            throw new StandingsPredictionException("A team cannot be in both G6 and Z4");
        }
    }

    private List<String> normalize(List<String> teams) {
        List<String> normalized = new ArrayList<>();
        for (String team : teams) {
            normalized.add(team == null ? "" : team.trim().toLowerCase(Locale.ROOT));
        }
        return normalized.stream().collect(Collectors.toList());
    }
}
