package de.uniks.pmst25.project.util;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class Strings {

    private static final List<Runnable> languageChangeListeners =
            new CopyOnWriteArrayList<>();

    private static Language currentLanguage =
            Language.GERMAN;

    private Strings() {
    }

    public static Language getCurrentLanguage() {
        return currentLanguage;
    }

    public static void setCurrentLanguage(
            Language language
    ) {
        if (language == null
                || currentLanguage == language) {
            return;
        }

        currentLanguage = language;

        for (Runnable listener :
                languageChangeListeners) {
            listener.run();
        }
    }

    public static void toggleLanguage() {
        setCurrentLanguage(
                currentLanguage == Language.GERMAN
                        ? Language.ENGLISH
                        : Language.GERMAN
        );
    }

    public static void addLanguageChangeListener(
            Runnable listener
    ) {
        if (listener != null) {
            languageChangeListeners.add(
                    listener
            );
        }
    }

    public static void removeLanguageChangeListener(
            Runnable listener
    ) {
        languageChangeListeners.remove(
                listener
        );
    }

    private static String translated(
            String german,
            String english
    ) {
        return currentLanguage == Language.GERMAN
                ? german
                : english;
    }

    public static String loading() {
        return translated(
                "Wird geladen",
                "Loading"
        );
    }

    public static String setupStageTitle() {
        return translated(
                "UNO – Einrichtung",
                "UNO – Setup"
        );
    }

    public static String ingameStageTitle() {
        return translated(
                "UNO – Spiel",
                "UNO – Game"
        );
    }

    public static String resultStageTitle() {
        return translated(
                "UNO – Ergebnis",
                "UNO – Result"
        );
    }

    public static String setupTitle() {
        return translated(
                "UNO – Einrichtung",
                "UNO – Setup"
        );
    }

    public static String name() {
        return "Name:";
    }

    public static String playerNamePrompt() {
        return translated(
                "Spielername",
                "Player name"
        );
    }

    public static String playerNameRequired() {
        return translated(
                "Spieler auswählen oder Namen eingeben",
                "Select a player or enter a name"
        );
    }

    public static String bots() {
        return "Bots:";
    }

    public static String start() {
        return translated(
                "STARTEN",
                "START"
        );
    }

    public static String leaderboard() {
        return translated(
                "Bestenliste",
                "Leaderboard"
        );
    }

    public static String noScoreboardResults() {
        return translated(
                "Noch keine Spielergebnisse vorhanden.",
                "No player results available yet."
        );
    }

    public static String scoreboardEntry(
            String rank,
            String playerName,
            int wins,
            int losses,
            double winRate
    ) {
        return translated(
                String.format(
                        "%s  %-16s  %2d Siege  %2d Niederlagen  %3.0f%%",
                        rank,
                        playerName,
                        wins,
                        losses,
                        winRate
                ),
                String.format(
                        "%s  %-16s  %2d wins  %2d losses  %3.0f%%",
                        rank,
                        playerName,
                        wins,
                        losses,
                        winRate
                )
        );
    }

    public static String settings() {
        return translated(
                "Einstellungen",
                "Settings"
        );
    }

    public static String theme() {
        return translated(
                "Darstellung",
                "Theme"
        );
    }

    public static String light() {
        return translated(
                "Hell",
                "Light"
        );
    }

    public static String dark() {
        return translated(
                "Dunkel",
                "Dark"
        );
    }

    public static String gameMode() {
        return translated(
                "Spielmodus",
                "Game mode"
        );
    }

    public static String singleplayer() {
        return translated(
                "Einzelspieler",
                "Singleplayer"
        );
    }

    public static String multiplayer() {
        return translated(
                "Mehrspieler",
                "Multiplayer"
        );
    }

    public static String language() {
        return translated(
                "Sprache",
                "Language"
        );
    }

    public static String currentLanguageName() {
        return currentLanguage == Language.GERMAN
                ? "Deutsch"
                : "English";
    }

    public static String back() {
        return translated(
                "Zurück",
                "Back"
        );
    }

    public static String appName() {
        return "UNO";
    }

    public static String players() {
        return translated(
                "Spieler",
                "Players"
        );
    }

    public static String leave() {
        return translated(
                "Verlassen",
                "Leave"
        );
    }

    public static String drawPile() {
        return translated(
                "Ziehstapel",
                "Draw pile"
        );
    }

    public static String discardPile() {
        return translated(
                "Ablagestapel",
                "Discard pile"
        );
    }

    public static String skip() {
        return translated(
                "Überspringen",
                "Skip"
        );
    }

    public static String yourCards() {
        return translated(
                "Deine Karten",
                "Your cards"
        );
    }

    public static String red() {
        return translated(
                "Rot",
                "Red"
        );
    }

    public static String blue() {
        return translated(
                "Blau",
                "Blue"
        );
    }

    public static String green() {
        return translated(
                "Grün",
                "Green"
        );
    }

    public static String yellow() {
        return translated(
                "Gelb",
                "Yellow"
        );
    }

    public static String currentPlayer(
            String playerName
    ) {
        return translated(
                "Aktuell: " + playerName,
                "Current: " + playerName
        );
    }

    public static String nextPlayer(
            String playerName
    ) {
        return translated(
                "Danach: " + playerName,
                "Next: " + playerName
        );
    }

    public static String noCurrentPlayer() {
        return translated(
                "Aktuell: -",
                "Current: -"
        );
    }

    public static String noNextPlayer() {
        return translated(
                "Danach: -",
                "Next: -"
        );
    }

    public static String currentColor(
            String color
    ) {
        return translated(
                "AKTUELLE FARBE: "
                        + color.toUpperCase(),
                "CURRENT COLOR: "
                        + color.toUpperCase()
        );
    }

    public static String noCurrentColor() {
        return translated(
                "AKTUELLE FARBE: -",
                "CURRENT COLOR: -"
        );
    }

    public static String number(int number) {
        return translated(
                "ZAHL: " + number,
                "NUMBER: " + number
        );
    }

    public static String noNumber() {
        return translated(
                "ZAHL: -",
                "NUMBER: -"
        );
    }

    public static String action(
            String action
    ) {
        return translated(
                "AKTION: " + action,
                "ACTION: " + action
        );
    }

    public static String drawPenalty(
            int amount
    ) {
        return translated(
                "ZIEHSTRAFE: +"
                        + amount
                        + " KARTEN",
                "DRAW PENALTY: +"
                        + amount
                        + " CARDS"
        );
    }

    public static String cards(int amount) {
        if (currentLanguage == Language.GERMAN) {
            return amount == 1
                    ? "1 Karte"
                    : amount + " Karten";
        }

        return amount == 1
                ? "1 card"
                : amount + " cards";
    }

    public static String winner(
            String playerName
    ) {
        return translated(
                "Gewinner: " + playerName,
                "Winner: " + playerName
        );
    }

    public static String finalScores() {
        return translated(
                "Endstand",
                "Final scores"
        );
    }

    public static String colorName(
            String color
    ) {
        if (color == null
                || color.isBlank()) {
            return "-";
        }

        return switch (color.toLowerCase()) {
            case "red" -> red();
            case "blue" -> blue();
            case "green" -> green();
            case "yellow" -> yellow();

            case "any color" ->
                    translated(
                            "Beliebige Farbe",
                            "Any color"
                    );

            default -> color;
        };
    }

    public static String cardType(
            String type
    ) {
        if (type == null) {
            return "-";
        }

        return switch (type.toLowerCase()) {
            case "drawtwo" ->
                    translated(
                            "Zieh zwei",
                            "Draw two"
                    );

            case "skip" ->
                    translated(
                            "Aussetzen",
                            "Skip"
                    );

            case "reverse" ->
                    translated(
                            "Richtungswechsel",
                            "Reverse"
                    );

            case "wildcard" ->
                    translated(
                            "Farbwahl",
                            "Wild card"
                    );

            case "number" ->
                    translated(
                            "Zahl",
                            "Number"
                    );
            default -> type;
        };
    }
}