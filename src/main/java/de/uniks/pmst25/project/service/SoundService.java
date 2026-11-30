package de.uniks.pmst25.project.service;

import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.net.URL;
import java.util.Random;


public final class SoundService {

    private static final String SOUND_PATH =
            "/de/uniks/pmst25/project/sounds/";

    private static final AudioClip BUTTON =
            loadClip("button.wav");

    private static final AudioClip CARD_PLAY1 =
            loadClip("card-play1.wav");

    private static final AudioClip CARD_PLAY2 =
            loadClip("card-play2.wav");

    private static final AudioClip CARD_PLAY3 =
            loadClip("card-play3.wav");

    private static final AudioClip CARD_DRAW =
            loadClip("card-draw.wav");

    private static final AudioClip GAME_OVER_WIN =
            loadClip("game-over-win.wav");

    private static final AudioClip GAME_OVER_LOSE =
            loadClip("game-over-lose.wav");

    private static final Random RANDOM = new Random();

    private static MediaPlayer backgroundPlayer;

    private SoundService() {
    }

    private static AudioClip loadClip(String fileName) {
        URL url = SoundService.class.getResource(
                SOUND_PATH + fileName
        );

        if (url == null) {
            System.err.println(
                    "Sound nicht gefunden: " + fileName
            );
            return null;
        }

        return new AudioClip(url.toExternalForm());
    }

    private static void playClip(
            AudioClip clip,
            double volume
    ) {
        if (clip != null) {
            clip.play(volume);
        }
    }

    private static void playBackground(
            String fileName,
            double volume
    ) {
        stopBackground();

        URL url = SoundService.class.getResource(
                SOUND_PATH + fileName
        );

        if (url == null) {
            System.err.println(
                    "Musik nicht gefunden: " + fileName
            );
            return;
        }

        Media media = new Media(url.toExternalForm());
        backgroundPlayer = new MediaPlayer(media);

        backgroundPlayer.setVolume(volume);
        backgroundPlayer.setCycleCount(
                MediaPlayer.INDEFINITE
        );

        backgroundPlayer.play();
    }

    public static void playLobbyMusic() {
        playBackground(
                "lobby-music.wav",
                0.25
        );
    }

    public static void playGameMusic() {
        playBackground(
                "game-music.wav",
                0.22
        );
    }

    public static void stopBackground() {
        if (backgroundPlayer != null) {
            backgroundPlayer.stop();
            backgroundPlayer.dispose();
            backgroundPlayer = null;
        }
    }

    public static void playButton() {
        playClip(BUTTON, 0.35);
    }

    public static void playCardPlay() {
        switch (RANDOM.nextInt(3)) {
            case 0 -> playClip(CARD_PLAY1, 0.60);
            case 1 -> playClip(CARD_PLAY2, 0.60);
            case 2 -> playClip(CARD_PLAY3, 0.60);
        }
    }

    public static void playCardDraw() {
        playClip(CARD_DRAW, 0.55);
    }

    public static void playGameOverWin() {
        playClip(GAME_OVER_WIN, 0.80);
    }

    public static void playGameOverLose() {
        playClip(GAME_OVER_LOSE, 0.80);
    }
}