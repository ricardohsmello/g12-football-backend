package br.com.g12.service;

import br.com.g12.model.CompetitionDefaults;
import br.com.g12.model.Scoreboard;
import br.com.g12.model.StandingsDefaults;
import br.com.g12.port.ScoreboardPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class StandingsScoreboardService {

    private static final Logger log = LoggerFactory.getLogger(StandingsScoreboardService.class);
    private final ScoreboardPort scoreboardPort;

    public StandingsScoreboardService(ScoreboardPort scoreboardPort) {
        this.scoreboardPort = scoreboardPort;
    }

    /**
     * @param deltaByUser how many points each user's total must change by (new standings points
     *                    minus their previously credited standings points)
     */
    public void applyDeltas(String competitionId, int year, Map<String, Integer> deltaByUser) {
        String normalizedCompetitionId = CompetitionDefaults.competitionIdOrDefault(competitionId);

        Map<String, Integer> effectiveDeltas = deltaByUser.entrySet().stream()
                .filter(entry -> entry.getValue() != 0)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

        if (effectiveDeltas.isEmpty()) {
            log.info("Standings settlement produced no point changes for competition {} and year {}", normalizedCompetitionId, year);
            return;
        }

        List<String> usernames = new ArrayList<>(effectiveDeltas.keySet());
        List<Scoreboard> existingTotals = scoreboardPort.findByCompetitionIdAndRoundAndYearAndUsernames(
                normalizedCompetitionId, StandingsDefaults.TOTAL_ROUND, year, usernames);

        Map<String, Scoreboard> totalByUser = existingTotals.stream()
                .collect(Collectors.toMap(Scoreboard::username, s -> s));

        List<Scoreboard> updatedTotals = effectiveDeltas.entrySet().stream()
                .map(entry -> {
                    String username = entry.getKey();
                    int delta = entry.getValue();
                    Scoreboard existing = totalByUser.get(username);

                    int base = existing == null ? 0 : existing.points();
                    String id = existing == null ? null : existing.id();

                    return new Scoreboard(id, normalizedCompetitionId, StandingsDefaults.TOTAL_ROUND,
                            username, base + delta, year);
                })
                .toList();

        scoreboardPort.saveAll(updatedTotals);
        log.info("Applied standings deltas to total scoreboard for {} users (competition {}, year {})",
                updatedTotals.size(), normalizedCompetitionId, year);
    }
}
