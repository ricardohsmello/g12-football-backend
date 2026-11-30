package br.com.g12.http;

import br.com.g12.request.StandingsPredictionRequest;
import br.com.g12.response.PredictionWindowResponse;
import br.com.g12.response.StandingsPredictionResponse;
import br.com.g12.usecase.standings.FindStandingsPredictionUseCase;
import br.com.g12.usecase.standings.GetPredictionWindowUseCase;
import br.com.g12.usecase.standings.SubmitStandingsPredictionUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/standings-prediction")
public class StandingsPredictionController {

    private final SubmitStandingsPredictionUseCase submitUseCase;
    private final FindStandingsPredictionUseCase findUseCase;
    private final GetPredictionWindowUseCase getWindowUseCase;

    public StandingsPredictionController(SubmitStandingsPredictionUseCase submitUseCase,
                                         FindStandingsPredictionUseCase findUseCase,
                                         GetPredictionWindowUseCase getWindowUseCase) {
        this.submitUseCase = submitUseCase;
        this.findUseCase = findUseCase;
        this.getWindowUseCase = getWindowUseCase;
    }

    @PostMapping
    public ResponseEntity<StandingsPredictionResponse> submit(@RequestBody StandingsPredictionRequest request) {
        return ResponseEntity.ok(submitUseCase.execute(request));
    }

    @GetMapping
    public ResponseEntity<StandingsPredictionResponse> findForUser(
            @RequestParam("username") String username,
            @RequestParam(value = "competitionId", required = false) String competitionId,
            @RequestParam(value = "year", required = false) Integer year) {
        return findUseCase.findForUser(competitionId, year, username)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @GetMapping("/window")
    public ResponseEntity<PredictionWindowResponse> getWindow(
            @RequestParam(value = "competitionId", required = false) String competitionId,
            @RequestParam(value = "year", required = false) Integer year) {
        return ResponseEntity.ok(getWindowUseCase.execute(competitionId, year));
    }
}
