package de.uniks.pmst25.project.service;

import de.uniks.pmst25.project.model.Card;
import de.uniks.pmst25.project.model.Game;
import de.uniks.pmst25.project.model.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.WeakHashMap;

import static de.uniks.pmst25.project.Constants.*;

public class GameService {

    private Random rnGenerator = new Random();

    private final List<Card> discardPile =
            new ArrayList<>();

    private final Map<Game, Integer> pendingDrawPenalties =
            new WeakHashMap<>();

    public List<Card> getDiscardPile() {
        return discardPile;
    }

    public Game startGame(
            String playerName,
            int botCounter
    ) {
        Game game = new Game()
                .setName("UNO")
                .setGameState(GAME_STATE_PLAYING)
                .setClockwise(true);

        Player human = new Player()
                .setName(playerName)
                .setIsHuman(true);

        game.withPlayers(human);

        for (int i = 1; i <= botCounter; i++) {
            Player bot = new Player()
                    .setName("Bot " + i)
                    .setIsHuman(false);

            game.withPlayers(bot);
        }

        linkPlayersAsCircle(game);

        game.setCurrentPlayer(human);

        Card firstCard =
                createRandomFirstCard();

        game.withDiscardPile(firstCard);

        if (COLOR_WILD.equals(firstCard.getColor())
                || "any color".equals(firstCard.getColor())) {
            game.setCurrentColor(COLOR_RED);
        } else {
            game.setCurrentColor(
                    firstCard.getColor()
            );
        }

        game.setCurrentNumber(
                firstCard.getValue()
        );

        for (Player player : game.getPlayers()) {
            for (
                    int i = 0;
                    i < INITIAL_HAND_SIZE;
                    i++
            ) {
                player.withCards(
                        createRandomCard()
                );
            }
        }

        pendingDrawPenalties.put(
                game,
                0
        );

        return game;
    }

    public void linkPlayersAsCircle(Game game) {
        List<Player> players =
                game.getPlayers();

        if (players == null
                || players.isEmpty()) {
            return;
        }

        int size = players.size();

        for (int i = 0; i < size; i++) {
            Player current =
                    players.get(i);

            Player next =
                    players.get(
                            (i + 1) % size
                    );

            Player previous =
                    players.get(
                            (i - 1 + size) % size
                    );

            current.setNextPlayer(next);
            current.setPreviousPlayer(previous);
        }
    }

    public Player getNextPlayer(
            Game game,
            Player current
    ) {
        if (game == null || current == null) {
            return null;
        }

        return game.isClockwise()
                ? current.getNextPlayer()
                : current.getPreviousPlayer();
    }

    public Player getNextPlayerBasedOnDirection(
            Game game,
            Player current
    ) {
        return getNextPlayer(
                game,
                current
        );
    }

    public String randomColor() {
        return CARD_COLORS.get(
                rnGenerator.nextInt(
                        CARD_COLORS.size()
                )
        );
    }
    public int randomNumber(String color) {
        if (COLOR_WILD.equals(color)) {
            return 13;
        }

        return rnGenerator.nextInt(13);
    }

    public void setColorRed(Game game) {
        if (game != null) {
            game.setCurrentColor(COLOR_RED);
        }
    }

    public void setColorBlue(Game game) {
        if (game != null) {
            game.setCurrentColor(COLOR_BLUE);
        }
    }

    public void setColorGreen(Game game) {
        if (game != null) {
            game.setCurrentColor(COLOR_GREEN);
        }
    }

    public void setColorYellow(Game game) {
        if (game != null) {
            game.setCurrentColor(COLOR_YELLOW);
        }
    }

    public void playCard(
            Game game,
            Player player,
            Card card
    ) {
        if (game == null
                || player == null
                || card == null
                || player != game.getCurrentPlayer()
                || !player.getCards().contains(card)
                || cantPlayCard(game, card)) {
            return;
        }

        player.withoutCards(card);
        game.withDiscardPile(card);

        if (player.getCards().isEmpty()) {
            game.setWinner(player);
            game.setGameState("Finished");
            return;
        }

        switch (card.getType()) {
            case "drawtwo" -> {
                game.setCurrentColor(
                        card.getColor()
                );

                game.setCurrentNumber(
                        card.getValue()
                );

                playDrawTwo(
                        game,
                        player
                );
            }

            case "skip" -> {
                game.setCurrentColor(
                        card.getColor()
                );

                game.setCurrentNumber(
                        card.getValue()
                );

                playSkip(
                        game,
                        player
                );
            }

            case "reverse" -> {
                game.setCurrentColor(
                        card.getColor()
                );

                game.setCurrentNumber(
                        card.getValue()
                );

                playReverse(
                        game,
                        player
                );
            }

            case "number" -> {
                game.setCurrentColor(
                        card.getColor()
                );

                game.setCurrentNumber(
                        card.getValue()
                );

                playNumber(
                        game,
                        player
                );
            }

            case "wildcard" ->
                    game.setCurrentNumber(
                            card.getValue()
                    );

            default -> {
            }
        }
    }

    public void skip(Game game) {
        if (game == null
                || game.getCurrentPlayer() == null) {
            return;
        }

        Player current =
                game.getCurrentPlayer();

        game.setCurrentPlayer(
                getNextPlayerBasedOnDirection(
                        game,
                        current
                )
        );
    }

    public int getPendingDrawPenalty(
            Game game
    ) {
        return pendingDrawPenalties
                .getOrDefault(
                        game,
                        0
                );
    }

    public boolean hasPendingDrawPenalty(
            Game game
    ) {
        return getPendingDrawPenalty(game) > 0;
    }

    public void playDrawTwo(
            Game game,
            Player player
    ) {
        int newPenalty =
                getPendingDrawPenalty(game) + 2;

        pendingDrawPenalties.put(
                game,
                newPenalty
        );

        game.setCurrentPlayer(
                getNextPlayerBasedOnDirection(
                        game,
                        player
                )
        );
    }

    public List<Card> acceptDrawPenalty(
            Game game,
            Player player
    ) {
        if (game == null
                || player == null
                || player != game.getCurrentPlayer()) {
            return List.of();
        }

        int amount =
                getPendingDrawPenalty(game);

        if (amount <= 0) {
            return List.of();
        }

        List<Card> drawnCards =
                new ArrayList<>();

        for (int i = 0; i < amount; i++) {
            drawnCards.add(
                    drawCard(player)
            );
        }

        pendingDrawPenalties.put(
                game,
                0
        );

        game.setCurrentPlayer(
                getNextPlayerBasedOnDirection(
                        game,
                        player
                )
        );

        return drawnCards;
    }

    private Card createRandomFirstCard() {
        Card card =
                createRandomCard();

        if ("wildcard".equals(card.getType())) {
            card.setColor("any color");
        }

        return card;
    }

    public Card createRandomCard() {
        String color =
                randomColor();

        int value =
                randomNumber(color);

        Card card = new Card()
                .setColor(color)
                .setValue(value);

        if (value == 13) {
            card.setType("wildcard");
        } else if (value == 10) {
            card.setType("skip");
        } else if (value == 11) {
            card.setType("reverse");
        } else if (value == 12) {
            card.setType("drawtwo");
        } else {
            card.setType("number");
        }

        return card;
    }

    public Card drawCard(Player player) {
        Card drawn =
                createRandomCard();

        player.withCards(drawn);

        return drawn;
    }

    public boolean cantPlayCard(
            Game game,
            Card card
    ) {
        if (game == null
                || card == null
                || game.getDiscardPile().isEmpty()) {
            return true;
        }

        if (hasPendingDrawPenalty(game)) {
            return !"drawtwo".equals(
                    card.getType()
            );
        }

        if ("wildcard".equals(card.getType())) {
            return false;
        }

        Card top =
                game.getDiscardPile().get(
                        game.getDiscardPile().size() - 1
                );

        boolean colorMatches =
                card.getColor() != null
                        && (
                        card.getColor().equals(
                                game.getCurrentColor()
                        )
                                || "any color".equals(
                                game.getCurrentColor()
                        )
                                || "any color".equals(
                                card.getColor()
                        )
                );

        boolean numberMatches =
                "number".equals(card.getType())
                        && card.getValue()
                        == game.getCurrentNumber();

        boolean actionMatches =
                !"number".equals(card.getType())
                        && card.getType() != null
                        && card.getType().equals(
                        top.getType()
                );

        return !(
                colorMatches
                        || numberMatches
                        || actionMatches
        );
    }

    private void playNumber(
            Game game,
            Player player
    ) {
        game.setCurrentPlayer(
                getNextPlayerBasedOnDirection(
                        game,
                        player
                )
        );
    }

    private void playReverse(
            Game game,
            Player player
    ) {
        game.setClockwise(
                !game.isClockwise()
        );

        game.setCurrentPlayer(
                getNextPlayerBasedOnDirection(
                        game,
                        player
                )
        );
    }

    private void playSkip(
            Game game,
            Player player
    ) {
        Player skippedPlayer =
                getNextPlayerBasedOnDirection(
                        game,
                        player
                );

        game.setCurrentPlayer(
                getNextPlayerBasedOnDirection(
                        game,
                        skippedPlayer
                )
        );
    }

    public boolean checkGameOver(Game game) {
        if (game == null) {
            return false;
        }

        for (Player player : game.getPlayers()) {
            if (player.getCards().isEmpty()) {
                game.setWinner(player);
                game.setGameState("Finished");
                return true;
            }
        }

        return false;
    }

    public void setSeed(long seed) {
        rnGenerator =
                new Random(seed);
    }
}