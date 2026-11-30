package br.com.g12.http;

import br.com.g12.request.PredictionWindowRequest;
import br.com.g12.request.SettleStandingsRequest;
import br.com.g12.response.PredictionWindowResponse;
import br.com.g12.response.StandingsPredictionResponse;
import br.com.g12.response.StandingsSettlementResponse;
import br.com.g12.usecase.standings.FindStandingsPredictionUseCase;
import br.com.g12.usecase.standings.SettleStandingsPredictionUseCase;
import br.com.g12.usecase.standings.UpdatePredictionWindowUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/admin/standings-prediction")
public class StandingsAdminController {

    private final UpdatePredictionWindowUseCase updateWindowUseCase;
    private final SettleStandingsPredictionUseCase settleUseCase;
    private final FindStandingsPredictionUseCase findUseCase;

    public StandingsAdminController(UpdatePredictionWindowUseCase updateWindowUseCase,
                                    SettleStandingsPredictionUseCase settleUseCase,
                                    FindStandingsPredictionUseCase findUseCase) {
        this.updateWindowUseCase = updateWindowUseCase;
        this.settleUseCase = settleUseCase;
        this.findUseCase = findUseCase;
    }

    /** Open or close the prediction window for a season. */
    @PutMapping("/window")
    public ResponseEntity<PredictionWindowResponse> updateWindow(@RequestBody PredictionWindowRequest request) {
        return ResponseEntity.ok(updateWindowUseCase.execute(request));
    }

    /** Enter the official final table and score every prediction. Re-executable. */
    @PutMapping("/settle")
    public ResponseEntity<StandingsSettlementResponse> settle(@RequestBody SettleStandingsRequest request) {
        return ResponseEntity.ok(settleUseCase.execute(request));
    }

    /** All predictions for a season (admin review / leaderboard). */
    @GetMapping
    public ResponseEntity<List<StandingsPredictionResponse>> findAll(
            @RequestParam(value = "competitionId", required = false) String competitionId,
            @RequestParam(value = "year", required = false) Integer year) {
        return ResponseEntity.ok(findUseCase.findAll(competitionId, year));
    }
}
