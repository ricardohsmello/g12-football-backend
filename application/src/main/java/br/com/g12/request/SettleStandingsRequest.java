package br.com.g12.request;

import java.util.List;


public record SettleStandingsRequest(
        String competitionId,
        Integer year,
        List<String> g6,
        List<String> z4
) {
}
