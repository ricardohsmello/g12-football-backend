package br.com.g12.service;

import br.com.g12.model.StandingsDefaults;
import br.com.g12.model.StandingsPrediction;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class StandingsScoringService {

    public int calculate(StandingsPrediction prediction, List<String> actualG6, List<String> actualZ4) {
        // G6 is ordered: a team only scores if it is in the exact position.
        // Z4 is a group (no order): a team scores if it is anywhere in the official Z4.
        int hits = exactMatches(prediction.getG6(), actualG6)
                + membershipMatches(prediction.getZ4(), actualZ4);

        return hits * StandingsDefaults.POINTS_PER_POSITION;
    }

    private int exactMatches(List<String> predicted, List<String> actual) {
        if (predicted == null || actual == null) {
            return 0;
        }

        int positions = Math.min(predicted.size(), actual.size());
        int matches = 0;

        for (int i = 0; i < positions; i++) {
            if (sameTeam(predicted.get(i), actual.get(i))) {
                matches++;
            }
        }

        return matches;
    }

    private int membershipMatches(List<String> predicted, List<String> actual) {
        if (predicted == null || actual == null) {
            return 0;
        }

        Set<String> official = new HashSet<>();
        for (String team : actual) {
            if (team != null) {
                official.add(normalize(team));
            }
        }

        Set<String> alreadyCounted = new HashSet<>();
        int matches = 0;

        for (String team : predicted) {
            if (team == null) {
                continue;
            }
            String key = normalize(team);
            if (official.contains(key) && alreadyCounted.add(key)) {
                matches++;
            }
        }

        return matches;
    }

    private String normalize(String value) {
        return value.trim().toLowerCase(Locale.ROOT);
    }

    private boolean sameTeam(String a, String b) {
        if (a == null || b == null) {
            return false;
        }
        return a.trim().equalsIgnoreCase(b.trim());
    }
}
