package de.uniks.pmst25.project.controller;

import de.uniks.pmst25.project.App;
import de.uniks.pmst25.project.Main;
import de.uniks.pmst25.project.model.Game;
import de.uniks.pmst25.project.model.Player;
import de.uniks.pmst25.project.service.GameService;
import de.uniks.pmst25.project.util.Strings;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.text.Text;

import java.io.IOException;

public class ResultController extends Controller {

    @FXML
    private Button goBackToSetupControllerButton;

    @FXML
    private Text winnerText;

    @FXML
    private Text finalScoresTitleText;

    @FXML
    private Text playerScoresText;

    private final Game game;

    private final Runnable languageChangeListener =
            this::updateTexts;

    private Parent parent;

    public ResultController(
            App app,
            GameService gameService,
            Game game
    ) {
        super(app, gameService);
        this.game = game;
    }

    @Override
    public void init() {
        FXMLLoader loader = new FXMLLoader(
                Main.class.getResource(
                        "view/Result.fxml"
                )
        );

        loader.setController(this);

        try {
            parent = loader.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        Strings.addLanguageChangeListener(
                languageChangeListener
        );

        updateTexts();
    }

    @Override
    public Parent render() {
        goBackToSetupControllerButton
                .setOnAction(
                        this::goBackToSetup
                );

        updateTexts();

        return parent;
    }

    private void updateTexts() {
        finalScoresTitleText.setText(
                Strings.finalScores()
        );

        goBackToSetupControllerButton.setText(
                Strings.leave()
        );

        Player winner = game.getWinner();

        if (winner == null) {
            for (Player player : game.getPlayers()) {
                if (player.getCards().isEmpty()) {
                    winner = player;
                    break;
                }
            }
        }

        winnerText.setText(
                winner == null
                        ? ""
                        : Strings.winner(
                        winner.getName()
                )
        );

        StringBuilder scores =
                new StringBuilder();

        for (Player player : game.getPlayers()) {
            scores.append(player.getName())
                    .append(": ")
                    .append(
                            Strings.cards(
                                    player.getCards().size()
                            )
                    )
                    .append(System.lineSeparator());
        }

        playerScoresText.setText(
                scores.toString()
        );
    }

    private void goBackToSetup(
            ActionEvent actionEvent
    ) {
        app.showSetup();
    }

    @Override
    public void destroy() {
        Strings.removeLanguageChangeListener(
                languageChangeListener
        );

        parent = null;

        super.destroy();
    }
}