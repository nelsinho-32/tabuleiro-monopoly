package br.com.monopoly.presentation.rest;

import br.com.monopoly.application.GameEngine;
import br.com.monopoly.application.MatchSummary;
import br.com.monopoly.domain.model.GameConfig;
import br.com.monopoly.domain.model.GameMatch;
import br.com.monopoly.domain.model.LuckCardDeck;
import br.com.monopoly.domain.model.RandomDice;
import br.com.monopoly.domain.pattern.command.CommandResult;
import br.com.monopoly.domain.pattern.factory.DefaultBoardFactory;
import br.com.monopoly.domain.pattern.strategy.LastSolventPlayerStrategy;
import br.com.monopoly.domain.pattern.strategy.MaxRoundsWealthStrategy;
import br.com.monopoly.presentation.rest.dto.CreateGameRequest;
import br.com.monopoly.presentation.rest.dto.GameStateResponse;
import br.com.monopoly.presentation.rest.dto.TradeRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/games")
public class GameController {

    private final GameEngine gameEngine;

    public GameController(GameEngine gameEngine) {
        this.gameEngine = gameEngine;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GameStateResponse createGame(@RequestBody CreateGameRequest request) {
        if (request == null || request.players() == null) {
            throw new IllegalArgumentException("Lista de jogadores e obrigatoria.");
        }

        List<GameEngine.PlayerInput> players = request.players().stream()
                .map(p -> new GameEngine.PlayerInput(p.name(), p.character()))
                .toList();

        GameConfig.Builder configBuilder = GameConfig.builder();
        if (request.initialBalance() != null) {
            configBuilder.initialBalance(request.initialBalance());
        }
        if (request.lapReward() != null) {
            configBuilder.lapReward(request.lapReward());
        }
        if (request.maxRounds() != null) {
            configBuilder.maxRounds(request.maxRounds());
        }
        if (Boolean.TRUE.equals(request.useMaxRoundsVictory())) {
            configBuilder.victoryStrategy(new MaxRoundsWealthStrategy());
        } else {
            configBuilder.victoryStrategy(new LastSolventPlayerStrategy());
        }

        boolean shuffle = request.shuffleOrder() == null || request.shuffleOrder();
        GameMatch match = gameEngine.createMatch(
                players,
                configBuilder.build(),
                new DefaultBoardFactory(),
                new RandomDice(),
                LuckCardDeck.createDefault(),
                shuffle
        );
        return GameStateResponse.from(match);
    }

    @GetMapping("/{matchId}")
    public GameStateResponse getState(@PathVariable String matchId) {
        return GameStateResponse.from(gameEngine.getMatch(matchId));
    }

    @PostMapping("/{matchId}/roll")
    public ActionResponse roll(@PathVariable String matchId) {
        CommandResult result = gameEngine.rollAndMove(matchId);
        return new ActionResponse(result.success(), result.message(), GameStateResponse.from(result.match()));
    }

    @PostMapping("/{matchId}/buy")
    public ActionResponse buy(@PathVariable String matchId) {
        CommandResult result = gameEngine.buyPendingProperty(matchId);
        return new ActionResponse(result.success(), result.message(), GameStateResponse.from(result.match()));
    }

    @PostMapping("/{matchId}/properties/{propertyId}/upgrade")
    public ActionResponse upgrade(@PathVariable String matchId, @PathVariable String propertyId) {
        CommandResult result = gameEngine.upgradeProperty(matchId, propertyId);
        return new ActionResponse(result.success(), result.message(), GameStateResponse.from(result.match()));
    }

    @PostMapping("/{matchId}/properties/{propertyId}/sell")
    public ActionResponse sell(@PathVariable String matchId, @PathVariable String propertyId) {
        CommandResult result = gameEngine.sellPropertyToBank(matchId, propertyId);
        return new ActionResponse(result.success(), result.message(), GameStateResponse.from(result.match()));
    }

    @PostMapping("/{matchId}/bail")
    public ActionResponse payBail(@PathVariable String matchId) {
        CommandResult result = gameEngine.payBail(matchId);
        return new ActionResponse(result.success(), result.message(), GameStateResponse.from(result.match()));
    }

    @PostMapping("/{matchId}/trade")
    public ActionResponse trade(@PathVariable String matchId, @RequestBody TradeRequest request) {
        CommandResult result = gameEngine.executeTrade(
                matchId,
                request.proposerId(),
                request.recipientId(),
                request.offeredPropertyIds(),
                request.requestedPropertyIds(),
                request.offeredCash() != null ? request.offeredCash() : BigDecimal.ZERO,
                request.requestedCash() != null ? request.requestedCash() : BigDecimal.ZERO,
                request.acceptedByRecipient()
        );
        return new ActionResponse(result.success(), result.message(), GameStateResponse.from(result.match()));
    }

    @PostMapping("/{matchId}/end-turn")
    public GameStateResponse endTurn(@PathVariable String matchId) {
        return GameStateResponse.from(gameEngine.endTurn(matchId));
    }

    @GetMapping("/{matchId}/summary")
    public MatchSummary summary(@PathVariable String matchId) {
        return gameEngine.getSummary(matchId);
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP");
    }

    public record ActionResponse(boolean success, String message, GameStateResponse state) {
    }
}
