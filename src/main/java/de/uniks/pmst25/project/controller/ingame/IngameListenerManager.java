package de.uniks.pmst25.project.controller.ingame;

import de.uniks.pmst25.project.model.Card;
import de.uniks.pmst25.project.model.Game;
import de.uniks.pmst25.project.model.Player;
import javafx.application.Platform;

import java.beans.PropertyChangeListener;
import java.util.HashMap;
import java.util.Map;

public final class IngameListenerManager {

    private final Game game;

    private final Runnable onPlayerCardsChanged;
    private final Runnable onCurrentPlayerChanged;
    private final Runnable onDiscardPileChanged;
    private final Runnable onGameStateChanged;

    private final Map<
            Player,
            PropertyChangeListener
            > playerListeners =
            new HashMap<>();

    private PropertyChangeListener gameListener;

    private boolean destroyed;

    public IngameListenerManager(
            Game game,
            Runnable onPlayerCardsChanged,
            Runnable onCurrentPlayerChanged,
            Runnable onDiscardPileChanged,
            Runnable onGameStateChanged
    ) {
        this.game = game;
        this.onPlayerCardsChanged =
                onPlayerCardsChanged;
        this.onCurrentPlayerChanged =
                onCurrentPlayerChanged;
        this.onDiscardPileChanged =
                onDiscardPileChanged;
        this.onGameStateChanged =
                onGameStateChanged;
    }

    public void register() {
        registerPlayerListeners();
        registerGameListener();
    }

    private void registerPlayerListeners() {
        for (Player player
                : game.getPlayers()) {

            PropertyChangeListener listener =
                    event -> {
                        if (!Player.PROPERTY_CARDS
                                .equals(
                                        event.getPropertyName()
                                )) {
                            return;
                        }

                        Platform.runLater(() -> {
                            if (!destroyed) {
                                onPlayerCardsChanged.run();
                            }
                        });
                    };

            player.listeners()
                    .addPropertyChangeListener(
                            listener
                    );

            playerListeners.put(
                    player,
                    listener
            );
        }
    }

    private void registerGameListener() {
        gameListener = event -> {
            Runnable action =
                    switch (
                            event.getPropertyName()
                            ) {
                        case Game.PROPERTY_CURRENT_PLAYER ->
                                onCurrentPlayerChanged;

                        case Game.PROPERTY_DISCARD_PILE,
                             Game.PROPERTY_CURRENT_COLOR,
                             Game.PROPERTY_CURRENT_NUMBER ->
                                onDiscardPileChanged;

                        case Game.PROPERTY_GAME_STATE,
                             Game.PROPERTY_WINNER ->
                                onGameStateChanged;

                        default -> null;
                    };

            if (action == null) {
                return;
            }

            Platform.runLater(() -> {
                if (!destroyed) {
                    action.run();
                }
            });
        };

        game.listeners()
                .addPropertyChangeListener(
                        gameListener
                );
    }

    public void destroy() {
        destroyed = true;

        for (
                Map.Entry<
                        Player,
                        PropertyChangeListener
                        > entry
                : playerListeners.entrySet()
        ) {
            entry.getKey()
                    .listeners()
                    .removePropertyChangeListener(
                            entry.getValue()
                    );
        }

        playerListeners.clear();

        if (gameListener != null) {
            game.listeners()
                    .removePropertyChangeListener(
                            gameListener
                    );

            gameListener = null;
        }
    }
}