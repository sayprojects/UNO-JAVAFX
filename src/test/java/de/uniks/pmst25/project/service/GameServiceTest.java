package de.uniks.pmst25.project.service;

import de.uniks.pmst25.project.model.Card;
import de.uniks.pmst25.project.model.Game;
import de.uniks.pmst25.project.model.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameServiceTest {

    private GameService gameService;
    private Game game;
    private Player player1;
    private Player player2;
    private Player player3;

    @BeforeEach
    void setUp() {
        gameService =
                new GameService();

        game = new Game()
                .setName("UNO")
                .setGameState("Playing")
                .setClockwise(true);

        player1 = new Player()
                .setName("Mustafa")
                .setIsHuman(true);

        player2 = new Player()
                .setName("Anna")
                .setIsHuman(false);

        player3 = new Player()
                .setName("Tom")
                .setIsHuman(false);

        game.withPlayers(
                player1,
                player2,
                player3
        );

        gameService.linkPlayersAsCircle(
                game
        );

        player1.withCards(
                createCard(
                        "red",
                        12,
                        "drawtwo"
                ),
                createCard(
                        "red",
                        3,
                        "number"
                )
        );

        player2.withCards(
                createCard(
                        "yellow",
                        4,
                        "number"
                ),
                createCard(
                        "blue",
                        6,
                        "number"
                )
        );

        player3.withCards(
                createCard(
                        "green",
                        3,
                        "number"
                ),
                createCard(
                        "red",
                        4,
                        "number"
                )
        );

        Card firstCard =
                createCard(
                        "red",
                        1,
                        "number"
                );

        game.withDiscardPile(
                firstCard
        );

        game.setCurrentColor(
                firstCard.getColor()
        );

        game.setCurrentNumber(
                firstCard.getValue()
        );

        for (int i = 0; i < 10; i++) {
            game.withDrawPile(
                    gameService
                            .createRandomCard()
            );
        }

        game.setCurrentPlayer(
                player1
        );
    }

    @Test
    void shouldStackDrawTwoCards() {
        Card firstDrawTwo =
                player1.getCards()
                        .stream()
                        .filter(card ->
                                "drawtwo".equals(
                                        card.getType()
                                )
                        )
                        .findFirst()
                        .orElseThrow();

        Card secondDrawTwo =
                createCard(
                        "blue",
                        12,
                        "drawtwo"
                );

        player2.withCards(
                secondDrawTwo
        );

        int player2CardsBefore =
                player2.getCards().size();

        gameService.playCard(
                game,
                player1,
                firstDrawTwo
        );

        assertEquals(
                2,
                gameService
                        .getPendingDrawPenalty(
                                game
                        )
        );

        assertSame(
                player2,
                game.getCurrentPlayer()
        );

        assertEquals(
                player2CardsBefore,
                player2.getCards().size()
        );

        assertFalse(
                gameService.cantPlayCard(
                        game,
                        secondDrawTwo
                )
        );

        gameService.playCard(
                game,
                player2,
                secondDrawTwo
        );

        assertEquals(
                4,
                gameService
                        .getPendingDrawPenalty(
                                game
                        )
        );

        assertSame(
                player3,
                game.getCurrentPlayer()
        );

        int player3CardsBefore =
                player3.getCards().size();

        List<Card> drawnCards =
                gameService.acceptDrawPenalty(
                        game,
                        player3
                );

        assertEquals(
                4,
                drawnCards.size()
        );

        assertEquals(
                player3CardsBefore + 4,
                player3.getCards().size()
        );

        assertEquals(
                0,
                gameService
                        .getPendingDrawPenalty(
                                game
                        )
        );

        assertSame(
                player1,
                game.getCurrentPlayer()
        );
    }

    @Test
    void shouldAllowOnlyDrawTwoDuringPenalty() {
        Card firstDrawTwo =
                player1.getCards()
                        .stream()
                        .filter(card ->
                                "drawtwo".equals(
                                        card.getType()
                                )
                        )
                        .findFirst()
                        .orElseThrow();

        gameService.playCard(
                game,
                player1,
                firstDrawTwo
        );

        Card anotherDrawTwo =
                createCard(
                        "green",
                        12,
                        "drawtwo"
                );

        Card normalCard =
                createCard(
                        "red",
                        3,
                        "number"
                );

        Card wildcard =
                createCard(
                        "black",
                        13,
                        "wildcard"
                );

        assertFalse(
                gameService.cantPlayCard(
                        game,
                        anotherDrawTwo
                )
        );

        assertTrue(
                gameService.cantPlayCard(
                        game,
                        normalCard
                )
        );

        assertTrue(
                gameService.cantPlayCard(
                        game,
                        wildcard
                )
        );
    }

    @Test
    void shouldReverseDirection() {
        Card reverse =
                createCard(
                        "red",
                        11,
                        "reverse"
                );

        player1.withCards(
                reverse
        );

        assertTrue(
                game.isClockwise()
        );

        assertSame(
                player1,
                game.getCurrentPlayer()
        );

        gameService.playCard(
                game,
                player1,
                reverse
        );

        assertFalse(
                game.isClockwise()
        );

        assertSame(
                player3,
                game.getCurrentPlayer()
        );

        assertSame(
                player2,
                gameService
                        .getNextPlayerBasedOnDirection(
                                game,
                                player3
                        )
        );
    }

    @Test
    void shouldDrawCard() {
        int cardsBefore =
                player1.getCards().size();

        Card card =
                gameService.drawCard(
                        player1
                );

        assertNotNull(
                card
        );

        assertTrue(
                player1.getCards()
                        .contains(card)
        );

        assertEquals(
                cardsBefore + 1,
                player1.getCards().size()
        );
    }

    @Test
    void shouldNotAllowPlayerOutsideTheirTurn() {
        Card playableCard =
                player2.getCards()
                        .stream()
                        .filter(card ->
                                "yellow".equals(
                                        card.getColor()
                                )
                        )
                        .findFirst()
                        .orElseThrow();

        /*
         * Die gelbe Karte wird passend gemacht,
         * während weiterhin player1 am Zug ist.
         */
        game.setCurrentColor(
                "yellow"
        );

        int cardsBefore =
                player2.getCards().size();

        gameService.playCard(
                game,
                player2,
                playableCard
        );

        assertEquals(
                cardsBefore,
                player2.getCards().size()
        );

        assertFalse(
                game.getDiscardPile()
                        .contains(playableCard)
        );

        assertSame(
                player1,
                game.getCurrentPlayer()
        );
    }

    @Test
    void shouldNotAllowForeignCard() {
        Card foreignCard =
                createCard(
                        "red",
                        8,
                        "number"
                );

        gameService.playCard(
                game,
                player1,
                foreignCard
        );

        assertFalse(
                game.getDiscardPile()
                        .contains(foreignCard)
        );

        assertSame(
                player1,
                game.getCurrentPlayer()
        );
    }

    @Test
    void shouldFinishGameWhenPlayerHasNoCards() {
        Card lastCard =
                createCard(
                        "red",
                        3,
                        "number"
                );

        player1.withoutCards(
                List.copyOf(
                        player1.getCards()
                )
        );

        player1.withCards(
                lastCard
        );

        assertEquals(
                1,
                player1.getCards().size()
        );

        assertSame(
                lastCard,
                player1.getCards().getFirst()
        );

        gameService.playCard(
                game,
                player1,
                lastCard
        );

        assertTrue(
                player1.getCards().isEmpty()
        );

        assertEquals(
                "Finished",
                game.getGameState()
        );

        assertSame(
                player1,
                game.getWinner()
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