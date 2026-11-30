package de.uniks.pmst25.project;

import java.util.List;

public final class Constants {

    public static final int INITIAL_HAND_SIZE = 7;

    public static final String COLOR_RED = "red";
    public static final String COLOR_GREEN = "green";
    public static final String COLOR_BLUE = "blue";
    public static final String COLOR_YELLOW = "yellow";
    public static final String COLOR_WILD = "black";

    public static final String TYPE_NUMBER = "number";
    public static final String TYPE_SKIP = "skip";
    public static final String TYPE_REVERSE = "reverse";
    public static final String TYPE_DRAW_TWO = "drawtwo";
    public static final String TYPE_WILDCARD = "wildcard";

    public static final String GAME_STATE_SETUP = "Setup";
    public static final String GAME_STATE_PLAYING = "Playing";
    public static final String GAME_STATE_FINISHED = "Finished";

    public static final List<String> CARD_COLORS = List.of(
            COLOR_RED,
            COLOR_RED,
            COLOR_GREEN,
            COLOR_GREEN,
            COLOR_BLUE,
            COLOR_BLUE,
            COLOR_YELLOW,
            COLOR_YELLOW,
            COLOR_WILD
    );

    public static final String SCOREBOARD_FILE =
            "data/scoreboard.json";

    public static final String CARDS_PATH =
            "/de/uniks/pmst25/project/cards/";

    private Constants() {
    }
}