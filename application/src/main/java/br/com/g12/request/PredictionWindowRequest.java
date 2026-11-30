package br.com.g12.request;

import java.util.Date;

public record PredictionWindowRequest(
        String competitionId,
        Integer year,
        boolean open,
        Date closeAt
) {
}
