package de.uniks.pmst25.project;

import de.uniks.pmst25.project.controller.Controller;
import de.uniks.pmst25.project.controller.IngameController;
import de.uniks.pmst25.project.controller.ResultController;
import de.uniks.pmst25.project.controller.SetupController;
import de.uniks.pmst25.project.model.Game;
import de.uniks.pmst25.project.model.Player;
import de.uniks.pmst25.project.service.Colorization;
import de.uniks.pmst25.project.service.GameService;
import de.uniks.pmst25.project.service.ScoreboardService;
import de.uniks.pmst25.project.service.SoundService;
import de.uniks.pmst25.project.util.Strings;
import fr.brouillard.oss.cssfx.CSSFX;
import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.scene.Scene;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import org.kordamp.bootstrapfx.BootstrapFX;

import static de.uniks.pmst25.project.Constants.COLOR_BLUE;
import static de.uniks.pmst25.project.Constants.COLOR_GREEN;
import static de.uniks.pmst25.project.Constants.COLOR_RED;
import static de.uniks.pmst25.project.Constants.COLOR_YELLOW;

public class App extends Application {

    private Stage stage;
    private Controller controller;
    private GameService gameService;
    private Game currentGame;

    private final ScoreboardService scoreboardService =
            new ScoreboardService();

    private final Runnable languageChangeListener =
            this::updateStageTitle;

    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;
        gameService = new GameService();

        Scene scene = new Scene(
                new Label(Strings.loading()),
                1100,
                700
        );

        scene.getStylesheets().add(
                BootstrapFX.bootstrapFXStylesheet()
        );

        var unoCss = App.class.getResource(
                "/de/uniks/pmst25/project/styles/uno.css"
        );

        if (unoCss != null) {
            scene.getStylesheets().add(
                    unoCss.toExternalForm()
            );
        }

        scene.addEventFilter(
                ActionEvent.ACTION,
                event -> {
                    if (event.getTarget()
                            instanceof ButtonBase) {
                        SoundService.playButton();
                    }
                }
        );

        CSSFX.start();

        stage.setScene(scene);
        stage.setResizable(true);
        stage.setMinWidth(800);
        stage.setMinHeight(500);

        Colorization.setThemeChangeListener(
                this::applyTheme
        );

        Strings.addLanguageChangeListener(
                languageChangeListener
        );

        showSetup();

        stage.centerOnScreen();
        stage.show();
    }

    @Override
    public void stop() {
        SoundService.stopBackground();

        Colorization.setThemeChangeListener(null);

        Strings.removeLanguageChangeListener(
                languageChangeListener
        );

        cleanup();
    }

    public void showSetup() {
        currentGame = null;

        show(
                new SetupController(
                        this,
                        gameService
                )
        );

        updateStageTitle();
        SoundService.playLobbyMusic();
    }

    public void showIngame(Game game) {
        currentGame = game;

        show(
                new IngameController(
                        this,
                        gameService,
                        game,
                        scoreboardService
                )
        );

        updateStageTitle();
        SoundService.playGameMusic();
    }

    public void showResult() {
        if (currentGame == null) {
            showSetup();
            return;
        }

        SoundService.stopBackground();

        show(
                new ResultController(
                        this,
                        gameService,
                        currentGame
                )
        );

        updateStageTitle();

        Player winner = currentGame.getWinner();

        if (winner == null) {
            for (Player player
                    : currentGame.getPlayers()) {
                if (player.getCards().isEmpty()) {
                    winner = player;
                    break;
                }
            }
        }

        if (winner != null
                && winner.isHuman()) {
            SoundService.playGameOverWin();
        } else {
            SoundService.playGameOverLose();
        }
    }

    public void applyTheme() {
        if (stage == null
                || stage.getScene() == null
                || stage.getScene().getRoot() == null) {
            return;
        }

        String unoColors = String.format(
                "-uno-red: %s;"
                        + "-uno-green: %s;"
                        + "-uno-blue: %s;"
                        + "-uno-yellow: %s;",
                COLOR_RED,
                COLOR_GREEN,
                COLOR_BLUE,
                COLOR_YELLOW
        );

        stage.getScene()
                .getRoot()
                .setStyle(
                        Colorization.getRootStyle()
                                + unoColors
                );
    }

    private void updateStageTitle() {
        if (stage == null
                || controller == null) {
            return;
        }

        if (controller
                instanceof SetupController) {
            stage.setTitle(
                    Strings.setupStageTitle()
            );
            return;
        }

        if (controller
                instanceof IngameController) {
            stage.setTitle(
                    Strings.ingameStageTitle()
            );
            return;
        }

        if (controller
                instanceof ResultController) {
            stage.setTitle(
                    Strings.resultStageTitle()
            );
        }
    }

    public Game getCurrentGame() {
        return currentGame;
    }

    public GameService getGameService() {
        return gameService;
    }

    private void show(
            Controller newController
    ) {
        cleanup();

        controller = newController;

        controller.init();

        stage.getScene().setRoot(
                controller.render()
        );

        applyTheme();
    }

    private void cleanup() {
        if (controller == null) {
            return;
        }

        controller.destroy();
        controller = null;
    }
}