package de.uniks.pmst25.project.service;

import de.uniks.pmst25.project.model.Card;
import de.uniks.pmst25.project.model.Game;
import de.uniks.pmst25.project.model.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BotServiceTest {

    private GameService gameService;
    private BotService botService;
    private Game game;
    private Player bot;
    private Player human;

    @BeforeEach
    void setUp() {
        gameService = new GameService();

        botService = new BotService(
                gameService
        );

        game = new Game()
                .setName("UNO")
                .setGameState("Playing")
                .setClockwise(true);

        bot = new Player()
                .setName("Bot")
                .setIsHuman(false);

        human = new Player()
                .setName("Human")
                .setIsHuman(true);

        game.withPlayers(
                bot,
                human
        );

        human.withCards(
                createCard(
                        "blue",
                        1,
                        "number"
                )
        );

        gameService.linkPlayersAsCircle(
                game
        );
        game.setCurrentPlayer(bot);

        Card firstCard = createCard(
                "red",
                5,
                "number"
        );

        game.withDiscardPile(firstCard);
        game.setCurrentColor("red");
        game.setCurrentNumber(5);

        gameService.setSeed(42);
    }

    @Test
    void shouldPlayMatchingColor() {
        Card redSeven = createCard(
                "red",
                7,
                "number"
        );

        bot.withCards(
                redSeven,
                createCard(
                        "blue",
                        9,
                        "number"
                )
        );

        botService.takeTurn(
                game,
                bot
        );

        assertTrue(
                game.getDiscardPile()
                        .contains(redSeven)
        );

        assertFalse(
                bot.getCards()
                        .contains(redSeven)
        );

        assertSame(
                human,
                game.getCurrentPlayer()
        );
    }

    @Test
    void shouldDrawWhenNoCardMatches() {
        Card blueNine = createCard(
                "blue",
                9,
                "number"
        );

        bot.withCards(blueNine);

        int cardsBefore =
                bot.getCards().size();

        botService.takeTurn(
                game,
                bot
        );

        assertTrue(
                bot.getCards().size()
                        >= cardsBefore
        );

        assertSame(
                human,
                game.getCurrentPlayer()
        );
    }

    @Test
    void shouldPlayMatchingNumber() {
        Card topCard = createCard(
                "yellow",
                3,
                "number"
        );

        game.withDiscardPile(topCard);
        game.setCurrentColor("yellow");
        game.setCurrentNumber(3);

        Card correctCard = createCard(
                "green",
                3,
                "number"
        );

        Card wrongCard = createCard(
                "red",
                7,
                "number"
        );

        bot.withCards(
                correctCard,
                wrongCard
        );

        botService.takeTurn(
                game,
                bot
        );

        assertSame(
                correctCard,
                game.getDiscardPile()
                        .getLast()
        );

        assertFalse(
                bot.getCards()
                        .contains(correctCard)
        );

        assertSame(
                human,
                game.getCurrentPlayer()
        );
    }

    @Test
    void shouldStackDrawTwoPenalty() {
        Card topDrawTwo = createCard(
                "red",
                12,
                "drawtwo"
        );

        game.withDiscardPile(topDrawTwo);
        game.setCurrentColor("red");
        game.setCurrentNumber(12);

        Card botDrawTwo = createCard(
                "blue",
                12,
                "drawtwo"
        );

        bot.withCards(
                botDrawTwo,
                createCard(
                        "green",
                        7,
                        "number"
                )
        );
        /*
         * Erzeugt eine +2-Strafe und setzt danach
         * den Bot als aktuellen Spieler.
         *
         * Bei der Reihenfolge Bot -> Human ist
         * der nächste Spieler nach Human wieder Bot.
         */
        gameService.playDrawTwo(
                game,
                human
        );

        assertEquals(
                2,
                gameService.getPendingDrawPenalty(game)
        );

        assertSame(
                bot,
                game.getCurrentPlayer()
        );

        botService.takeTurn(
                game,
                bot
        );

        assertFalse(
                bot.getCards()
                        .contains(botDrawTwo)
        );

        assertTrue(
                game.getDiscardPile()
                        .contains(botDrawTwo)
        );

        assertEquals(
                4,
                gameService.getPendingDrawPenalty(game)
        );

        assertSame(
                human,
                game.getCurrentPlayer()
        );
    }

    @Test
    void shouldChooseMostCommonColorForWildcard() {
        Card wildcard = createCard(
                "black",
                13,
                "wildcard"
        );

        bot.withCards(
                wildcard,
                createCard(
                        "green",
                        2,
                        "number"
                ),
                createCard(
                        "green",
                        8,
                        "number"
                ),
                createCard(
                        "blue",
                        4,
                        "number"
                )
        );

        botService.takeTurn(
                game,
                bot
        );

        assertEquals(
                "green",
                game.getCurrentColor()
        );

        assertFalse(
                bot.getCards()
                        .contains(wildcard)
        );
    }

    private Card createCard(
            String color,
            int value,
            String type
    ) {
        return new Card()
                .setColor(color)
                .setValue(value)
                .setType(type);
    }
}