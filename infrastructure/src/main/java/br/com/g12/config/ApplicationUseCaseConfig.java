package br.com.g12.config;

import br.com.g12.port.BetPort;
import br.com.g12.port.LiveMatchScorePort;
import br.com.g12.port.MatchPort;
import br.com.g12.port.PredictionWindowPort;
import br.com.g12.port.RagPort;
import br.com.g12.port.ScoreboardPort;
import br.com.g12.port.StandingsPredictionPort;
import br.com.g12.service.PredictionScoringService;
import br.com.g12.service.RagIngestDataService;
import br.com.g12.service.RoundScoreboardService;
import br.com.g12.service.StandingsScoreboardService;
import br.com.g12.service.StandingsScoringService;
import br.com.g12.usecase.bet.CountBettorsByRoundUseCase;
import br.com.g12.usecase.bet.CreateBetUseCase;
import br.com.g12.usecase.bet.ScoreBetsUseCase;
import br.com.g12.usecase.match.CloseExpiredMatchesUseCase;
import br.com.g12.usecase.match.CreateMatchUseCase;
import br.com.g12.usecase.match.FindMatchesWithUserBetsUseCase;
import br.com.g12.usecase.match.UpdateMatchScoreUseCase;
import br.com.g12.usecase.rag.RagAnswerQuestionUseCase;
import br.com.g12.usecase.rag.RagIngestDataUseCase;
import br.com.g12.usecase.live.GetLiveScoreboardUseCase;
import br.com.g12.usecase.live.UpdateLiveScoreUseCase;
import br.com.g12.usecase.round.FindCurrentRoundUseCase;
import br.com.g12.usecase.score.ScoreBoardUseCase;
import br.com.g12.usecase.standings.FindStandingsPredictionUseCase;
import br.com.g12.usecase.standings.GetPredictionWindowUseCase;
import br.com.g12.usecase.standings.SettleStandingsPredictionUseCase;
import br.com.g12.usecase.standings.SubmitStandingsPredictionUseCase;
import br.com.g12.usecase.standings.UpdatePredictionWindowUseCase;
import br.com.g12.validators.BetValidator;
import br.com.g12.validators.MatchValidator;
import br.com.g12.validators.ScoreValidator;
import br.com.g12.validators.StandingsPredictionValidator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApplicationUseCaseConfig {

    @Bean
    public MatchValidator matchValidator() {
        return new MatchValidator();
    }

    @Bean
    public ScoreValidator scoreValidator() {
        return new ScoreValidator();
    }

    @Bean
     public BetValidator betValidator(MatchPort matchPort) {
        return new BetValidator(matchPort);
    }

    @Bean
    public CreateMatchUseCase createMatchUseCase(MatchPort matchPort, MatchValidator matchValidator) {
        return new CreateMatchUseCase(matchPort, matchValidator);
    }

    @Bean
    public UpdateMatchScoreUseCase updateMatchScoreUseCase(MatchPort matchPort, ScoreValidator scoreValidator) {
        return new UpdateMatchScoreUseCase(matchPort, scoreValidator);
    }

    @Bean
    public CreateBetUseCase createBetUseCase(BetPort betPort, BetValidator betValidator) {
        return new CreateBetUseCase(betPort, betValidator);
    }

    @Bean
    public ScoreBetsUseCase scoreBetsUseCase(MatchPort matchPort, BetPort betPort, PredictionScoringService predictionScoringService, RoundScoreboardService roundScoreboardService) {
        return new ScoreBetsUseCase(matchPort, betPort, predictionScoringService, roundScoreboardService);
    }

    @Bean
    public FindMatchesWithUserBetsUseCase findMatchesWithUserBets(MatchPort matchPort) {
        return new FindMatchesWithUserBetsUseCase(matchPort);
    }

    @Bean
    public CloseExpiredMatchesUseCase closeExpiredMatchesUseCase(MatchPort matchPort, LiveMatchScorePort liveMatchScorePort) {
        return new CloseExpiredMatchesUseCase(matchPort, liveMatchScorePort);
    }

    @Bean
    public ScoreBoardUseCase scoreBoardUseCase(ScoreboardPort scoreboardPort) {
        return new ScoreBoardUseCase(scoreboardPort);
    }

    @Bean
    public FindCurrentRoundUseCase findNextOpenRoundUseCase(MatchPort matchPort) {
        return new FindCurrentRoundUseCase(matchPort);
    }

    @Bean
    public CountBettorsByRoundUseCase countBettorsByRoundUseCase(BetPort betPort) {
        return new CountBettorsByRoundUseCase(betPort);
    }

    @Bean
    public UpdateLiveScoreUseCase updateLiveScoreUseCase(MatchPort matchPort, LiveMatchScorePort liveMatchScorePort) {
        return new UpdateLiveScoreUseCase(matchPort, liveMatchScorePort);
    }

    @Bean
    public GetLiveScoreboardUseCase getLiveScoreboardUseCase(MatchPort matchPort, BetPort betPort,
                                                              LiveMatchScorePort liveMatchScorePort,
                                                              ScoreboardPort scoreboardPort,
                                                              PredictionScoringService predictionScoringService) {
        return new GetLiveScoreboardUseCase(matchPort, betPort, liveMatchScorePort, scoreboardPort, predictionScoringService);
    }

    @Bean
    public RagIngestDataUseCase ragIngestDataUseCase(RagIngestDataService ragIngestDataService, RagPort ragPort) {
        return new RagIngestDataUseCase(ragIngestDataService, ragPort);
    }

    @Bean
    public RagAnswerQuestionUseCase ragAnswerQuestionUseCase(RagPort ragPort) {
        return new RagAnswerQuestionUseCase(ragPort);
    }

    @Bean
    public StandingsPredictionValidator standingsPredictionValidator() {
        return new StandingsPredictionValidator();
    }

    @Bean
    public SubmitStandingsPredictionUseCase submitStandingsPredictionUseCase(StandingsPredictionPort standingsPredictionPort,
                                                                             PredictionWindowPort predictionWindowPort,
                                                                             StandingsPredictionValidator standingsPredictionValidator) {
        return new SubmitStandingsPredictionUseCase(standingsPredictionPort, predictionWindowPort, standingsPredictionValidator);
    }

    @Bean
    public FindStandingsPredictionUseCase findStandingsPredictionUseCase(StandingsPredictionPort standingsPredictionPort) {
        return new FindStandingsPredictionUseCase(standingsPredictionPort);
    }

    @Bean
    public SettleStandingsPredictionUseCase settleStandingsPredictionUseCase(StandingsPredictionPort standingsPredictionPort,
                                                                             StandingsScoringService standingsScoringService,
                                                                             StandingsScoreboardService standingsScoreboardService,
                                                                             StandingsPredictionValidator standingsPredictionValidator) {
        return new SettleStandingsPredictionUseCase(standingsPredictionPort, standingsScoringService, standingsScoreboardService, standingsPredictionValidator);
    }

    @Bean
    public GetPredictionWindowUseCase getPredictionWindowUseCase(PredictionWindowPort predictionWindowPort) {
        return new GetPredictionWindowUseCase(predictionWindowPort);
    }

    @Bean
    public UpdatePredictionWindowUseCase updatePredictionWindowUseCase(PredictionWindowPort predictionWindowPort) {
        return new UpdatePredictionWindowUseCase(predictionWindowPort);
    }

}
