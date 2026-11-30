package de.uniks.pmst25.project.model;

import org.fulib.builder.ClassModelDecorator;
import org.fulib.builder.ClassModelManager;
import org.fulib.builder.reflect.Link;

import java.util.List;

public class GenModel implements ClassModelDecorator {

    class Player {
        String name;
        boolean isHuman;


        @Link("players")
        Game game;
        @Link("nextPlayer")
        Player previousPlayer;
        @Link("previousPlayer")
        Player nextPlayer;
        @Link("owner")
        List<Card> cards;
    }

    class Game {
        String name;
        String gameState;
        boolean clockwise;
        String currentColor;
        int currentNumber;

        Player winner;
        List<Card> drawPile;
        List<Card> discardPile;


        @Link("game")
        List<Player> players;
        @Link
        Player currentPlayer;
        @Link
        Scoreboard scoreboard;
    }

    class Card {
        String type;
        String color;
        int value;

        @Link("cards")
        Player owner;
    }


    class Scoreboard {
        @Link
        List<ScoreboardPlayer> players;
    }

    class ScoreboardPlayer {
        String name;
        int wins;
        int losses;
    }

    @Override
    public void decorate(ClassModelManager m) {
        m.haveNestedClasses(GenModel.class);
    }
}
