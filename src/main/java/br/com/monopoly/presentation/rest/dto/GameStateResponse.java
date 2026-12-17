package br.com.monopoly.presentation.rest.dto;

import br.com.monopoly.domain.model.DiceRoll;
import br.com.monopoly.domain.model.GameEvent;
import br.com.monopoly.domain.model.GameMatch;
import br.com.monopoly.domain.model.Player;
import br.com.monopoly.domain.model.Property;
import br.com.monopoly.domain.pattern.factory.BoardSpace;
import br.com.monopoly.domain.pattern.factory.PropertySpace;

import java.math.BigDecimal;
import java.util.List;

public record GameStateResponse(
        String matchId,
        int round,
        boolean finished,
        String winnerName,
        String currentPlayerId,
        String currentPlayerName,
        boolean rolledThisTurn,
        DiceRoll lastRoll,
        PropertyView pendingPurchaseProperty,
        List<PlayerView> players,
        List<SpaceView> board,
        List<GameEvent> recentEvents
) {
    public record PlayerView(
            String id,
            String name,
            String character,
            BigDecimal balance,
            int position,
            String state,
            BigDecimal netWorth,
            List<PropertyView> properties
    ) {
    }

    public record PropertyView(
            String id,
            String name,
            String type,
            BigDecimal purchasePrice,
            BigDecimal baseRent,
            BigDecimal upgradeCost,
            int upgradeLevel,
            int maxUpgrades,
            boolean purchasable,
            boolean upgradeable,
            String ownerId,
            String ownerName
    ) {
        public static PropertyView from(Property p) {
            if (p == null) {
                return null;
            }
            return new PropertyView(
                    p.getId(),
                    p.getName(),
                    p.getType().name(),
                    p.getPurchasePrice(),
                    p.getBaseRent(),
                    p.getUpgradeCost(),
                    p.getUpgradeLevel(),
                    p.getMaxUpgrades(),
                    p.isPurchasable(),
                    p.isUpgradeable(),
                    p.getOwner() != null ? p.getOwner().getId() : null,
                    p.getOwner() != null ? p.getOwner().getName() : null
            );
        }
    }

    public record SpaceView(
            int index,
            String name,
            String spaceType,
            PropertyView property
    ) {
        public static SpaceView from(BoardSpace space) {
            PropertyView propView = space instanceof PropertySpace ps
                    ? PropertyView.from(ps.getProperty())
                    : null;
            return new SpaceView(space.getIndex(), space.getName(), space.getSpaceType(), propView);
        }
    }

    public static GameStateResponse from(GameMatch match) {
        List<PlayerView> playerViews = match.getPlayers().stream()
                .map(p -> new PlayerView(
                        p.getId(),
                        p.getName(),
                        p.getCharacter(),
                        p.getBalance(),
                        p.getPosition(),
                        p.getState().getName(),
                        p.calculateNetWorth(),
                        p.getProperties().stream().map(PropertyView::from).toList()
                ))
                .toList();

        List<SpaceView> spaceViews = match.getBoard().getSpaces().stream()
                .map(SpaceView::from)
                .toList();

        List<GameEvent> events = match.getEventHistory();
        int fromIndex = Math.max(0, events.size() - 15);
        List<GameEvent> recent = events.subList(fromIndex, events.size());

        Player current = match.getCurrentPlayer();
        return new GameStateResponse(
                match.getId(),
                match.getRound(),
                match.isFinished(),
                match.getWinner() != null ? match.getWinner().getName() : null,
                current != null ? current.getId() : null,
                current != null ? current.getName() : null,
                match.isRolledThisTurn(),
                match.getLastRoll(),
                PropertyView.from(match.getPendingPurchaseProperty()),
                playerViews,
                spaceViews,
                recent
        );
    }
}
