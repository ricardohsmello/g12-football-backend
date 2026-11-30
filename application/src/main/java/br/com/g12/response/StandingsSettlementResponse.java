package br.com.g12.response;

import java.util.List;

public record StandingsSettlementResponse(
        String competitionId,
        int year,
        List<String> g6,
        List<String> z4,
        int predictionsScored,
        List<UserStandingsPoints> results
) {
    public record UserStandingsPoints(String username, int pointsEarned) {
    }
}
