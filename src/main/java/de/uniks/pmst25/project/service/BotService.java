package de.uniks.pmst25.project.service;

import de.uniks.pmst25.project.model.Card;
import de.uniks.pmst25.project.model.Game;
import de.uniks.pmst25.project.model.Player;
import javafx.animation.PauseTransition;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class BotService {

    public interface AnimationHandler {

        void animatePlay(
                Card card,
                Runnable onFinished
        );

        void animateDraw(
                int amount,
                Runnable onFinished
        );
    }

    private final GameService gameService;
    private final AnimationHandler animationHandler;

    private final Random random =
            new Random();

    private final List<PauseTransition> activePauses =
            new ArrayList<>();

    public BotService(
            GameService gameService
    ) {
        this(
                gameService,
                null
        );
    }

    public BotService(
            GameService gameService,
            AnimationHandler animationHandler
    ) {
        this.gameService =
                gameService;

        this.animationHandler =
                animationHandler;
    }

    public void takeTurn(
            Game game,
            Player bot
    ) {
        if (game == null
                || bot == null
                || bot != game.getCurrentPlayer()
                || gameService.checkGameOver(game)) {
            return;
        }

        if (gameService.hasPendingDrawPenalty(game)) {
            handleDrawPenalty(
                    game,
                    bot
            );

            return;
        }

        Card cardToPlay =
                findPlayableCard(
                        game,
                        bot
                );

        if (cardToPlay != null) {
            runPlayAnimation(
                    cardToPlay,
                    () -> {
                        playBotCard(
                                game,
                                bot,
                                cardToPlay
                        );

                        continueWithNextBot(game);
                    }
            );

            return;
        }

        runDrawAnimation(
                1,
                () -> {
                    Card drawn =
                            gameService.drawCard(bot);

                    if (!gameService.cantPlayCard(
                            game,
                            drawn
                    )) {
                        runPlayAnimation(
                                drawn,
                                () -> {
                                    playBotCard(
                                            game,
                                            bot,
                                            drawn
                                    );

                                    continueWithNextBot(
                                            game
                                    );
                                }
                        );

                        return;
                    }

                    game.setCurrentPlayer(
                            gameService.getNextPlayer(
                                    game,
                                    bot
                            )
                    );

                    continueWithNextBot(game);
                }
        );
    }

    private void handleDrawPenalty(
            Game game,
            Player bot
    ) {
        Card drawTwo =
                bot.getCards()
                        .stream()
                        .filter(card ->
                                "drawtwo".equals(
                                        card.getType()
                                )
                        )
                        .findFirst()
                        .orElse(null);

        if (drawTwo != null) {
            runPlayAnimation(
                    drawTwo,
                    () -> {
                        gameService.playCard(
                                game,
                                bot,
                                drawTwo
                        );

                        continueWithNextBot(game);
                    }
            );

            return;
        }

        int amount =
                gameService.getPendingDrawPenalty(
                        game
                );

        runDrawAnimation(
                amount,
                () -> {
                    gameService.acceptDrawPenalty(
                            game,
                            bot
                    );

                    continueWithNextBot(game);
                }
        );
    }

    private Card findPlayableCard(
            Game game,
            Player bot
    ) {
        for (Card card : bot.getCards()) {
            if (!gameService.cantPlayCard(
                    game,
                    card
            )) {
                return card;
            }
        }

        return null;
    }

    private void playBotCard(
            Game game,
            Player bot,
            Card card
    ) {
        gameService.playCard(
                game,
                bot,
                card
        );

        if ("wildcard".equals(card.getType())) {
            game.setCurrentColor(
                    chooseColorForWildcard(bot)
            );

            game.setCurrentPlayer(
                    gameService.getNextPlayer(
                            game,
                            bot
                    )
            );
        }
    }

    private void continueWithNextBot(
            Game game
    ) {
        if (gameService.checkGameOver(game)) {
            return;
        }

        Player next =
                game.getCurrentPlayer();

        if (next != null
                && !next.isIsHuman()) {
            playBotTurn(
                    game,
                    next
            );
        }
    }

    public void playBotTurn(
            Game game,
            Player bot
    ) {
        if (game == null
                || bot == null
                || bot != game.getCurrentPlayer()) {
            return;
        }

        int delay =
                500 + random.nextInt(1000);

        PauseTransition pause =
                new PauseTransition(
                        Duration.millis(delay)
                );

        activePauses.add(pause);

        pause.setOnFinished(event -> {
            activePauses.remove(pause);

            takeTurn(
                    game,
                    bot
            );
        });

        pause.play();
    }

    private void runPlayAnimation(
            Card card,
            Runnable onFinished
    ) {
        if (animationHandler == null) {
            onFinished.run();
            return;
        }

        animationHandler.animatePlay(
                card,
                onFinished
        );
    }

    private void runDrawAnimation(
            int amount,
            Runnable onFinished
    ) {
        if (animationHandler == null) {
            onFinished.run();
            return;
        }

        animationHandler.animateDraw(
                amount,
                onFinished
        );
    }

    private String chooseColorForWildcard(
            Player bot
    ) {
        int red = 0;
        int blue = 0;
        int green = 0;
        int yellow = 0;

        for (Card card : bot.getCards()) {
            switch (card.getColor()) {
                case "red" -> red++;
                case "blue" -> blue++;
                case "green" -> green++;
                case "yellow" -> yellow++;
                default -> {
                }
            }
        }

        int maximum = red;
        String color = "red";

        if (blue > maximum) {
            maximum = blue;
            color = "blue";
        }

        if (green > maximum) {
            maximum = green;
            color = "green";
        }

        if (yellow > maximum) {
            color = "yellow";
        }

        return color;
    }

    public void shutdown() {
        for (PauseTransition pause : activePauses) {
            pause.stop();
        }

        activePauses.clear();
    }
}