package de.uniks.pmst25.project.controller;

import de.uniks.pmst25.project.App;
import de.uniks.pmst25.project.Main;
import de.uniks.pmst25.project.model.Game;
import de.uniks.pmst25.project.model.ScoreboardPlayer;
import de.uniks.pmst25.project.service.GameService;
import de.uniks.pmst25.project.service.ScoreboardService;
import de.uniks.pmst25.project.util.Strings;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.text.Text;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;

public class SetupController extends Controller {

    @FXML
    public TextField playerName;

    @FXML
    public Slider botSlider;

    @FXML
    public Button startGameButton;

    @FXML
    public ListView<String> AllTimeScoreListView;

    @FXML
    public Button settingsButton;

    @FXML
    private Text setupTitleText;

    @FXML
    private Label nameLabel;

    @FXML
    private Label botsLabel;

    @FXML
    private Text leaderboardTitleText;

    @FXML
    private SettingsController settingsPaneController;

    private final ScoreboardService scoreboardService =
            new ScoreboardService();

    private final ArrayList<ScoreboardPlayer> displayedPlayers =
            new ArrayList<>();

    private final Runnable languageChangeListener =
            this::updateTexts;

    private Parent parent;

    public SetupController(
            App app,
            GameService gameService
    ) {
        super(app, gameService);
    }

    @Override
    public void init() {
        FXMLLoader loader = new FXMLLoader(
                Main.class.getResource(
                        "view/Setup.fxml"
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
        settingsButton.setOnAction(event ->
                settingsPaneController.open()
        );

        scoreboardService.deleteBotFiles();

        playerName.setText("");

        startGameButton.setOnAction(
                this::startGame
        );

        AllTimeScoreListView.setOnMouseClicked(event -> {
            int selectedIndex =
                    AllTimeScoreListView
                            .getSelectionModel()
                            .getSelectedIndex();

            if (selectedIndex < 0
                    || selectedIndex
                    >= displayedPlayers.size()) {
                return;
            }

            ScoreboardPlayer selectedPlayer =
                    displayedPlayers.get(
                            selectedIndex
                    );

            playerName.setText(
                    selectedPlayer.getName()
            );

            playerName.positionCaret(
                    playerName.getText().length()
            );

            if (event.getClickCount() == 2) {
                startGame(null);
            }
        });

        loadScoreboardView();

        return parent;
    }

    private void updateTexts() {
        setupTitleText.setText(
                Strings.setupTitle()
        );

        nameLabel.setText(
                Strings.name()
        );

        botsLabel.setText(
                Strings.bots()
        );

        playerName.setPromptText(
                Strings.playerNamePrompt()
        );

        startGameButton.setText(
                Strings.start()
        );

        leaderboardTitleText.setText(
                Strings.leaderboard()
        );

        renderScoreboardView();
    }

    private void loadScoreboardView() {
        ArrayList<ScoreboardPlayer> players =
                scoreboardService.loadPlayers();

        players.sort(
                Comparator.comparingInt(
                                ScoreboardPlayer::getWins
                        )
                        .reversed()
                        .thenComparing(
                                Comparator.comparingDouble(
                                                this::getWinRate
                                        )
                                        .reversed()
                        )
                        .thenComparing(
                                ScoreboardPlayer::getName,
                                String.CASE_INSENSITIVE_ORDER
                        )
        );

        displayedPlayers.clear();
        displayedPlayers.addAll(players);

        renderScoreboardView();
    }

    private void renderScoreboardView() {
        if (AllTimeScoreListView == null) {
            return;
        }

        AllTimeScoreListView
                .getItems()
                .clear();

        for (int i = 0;
             i < displayedPlayers.size();
             i++) {

            ScoreboardPlayer player =
                    displayedPlayers.get(i);

            String rank = switch (i) {
                case 0 -> "🥇";
                case 1 -> "🥈";
                case 2 -> "🥉";
                default -> (i + 1) + ".";
            };

            AllTimeScoreListView
                    .getItems()
                    .add(
                            Strings.scoreboardEntry(
                                    rank,
                                    player.getName(),
                                    player.getWins(),
                                    player.getLosses(),
                                    getWinRate(player)
                            )
                    );
        }

        if (displayedPlayers.isEmpty()) {
            AllTimeScoreListView
                    .getItems()
                    .add(
                            Strings.noScoreboardResults()
                    );
        }
    }

    private double getWinRate(
            ScoreboardPlayer player
    ) {
        int games =
                player.getWins()
                        + player.getLosses();

        if (games == 0) {
            return 0;
        }

        return player.getWins()
                * 100.0
                / games;
    }

    private void startGame(
            ActionEvent actionEvent
    ) {
        String enteredName =
                playerName.getText();

        if (enteredName == null
                || enteredName.isBlank()) {

            playerName.clear();

            playerName.setPromptText(
                    Strings.playerNameRequired()
            );

            playerName.requestFocus();
            return;
        }

        int numberOfBots =
                (int) botSlider.getValue();

        Game game = gameService.startGame(
                enteredName.trim(),
                numberOfBots
        );

        app.showIngame(game);
    }

    @Override
    public void destroy() {
        Strings.removeLanguageChangeListener(
                languageChangeListener
        );

        if (settingsPaneController != null) {
            settingsPaneController.destroy();
        }

        parent = null;

        super.destroy();
    }
}