package de.uniks.pmst25.project.controller;

import de.uniks.pmst25.project.App;
import de.uniks.pmst25.project.Main;
import de.uniks.pmst25.project.controller.ingame.CardAnimationService;
import de.uniks.pmst25.project.controller.ingame.IngameListenerManager;
import de.uniks.pmst25.project.controller.ingame.IngameRenderer;
import de.uniks.pmst25.project.controller.ingame.IngameView;
import de.uniks.pmst25.project.model.Card;
import de.uniks.pmst25.project.model.Game;
import de.uniks.pmst25.project.model.Player;
import de.uniks.pmst25.project.service.BotService;
import de.uniks.pmst25.project.service.GameService;
import de.uniks.pmst25.project.service.ScoreboardService;
import de.uniks.pmst25.project.service.SoundService;
import de.uniks.pmst25.project.util.Strings;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.text.Text;

import java.io.IOException;

public class IngameController extends Controller {

    @FXML public Button leaveIngameButton;
    @FXML public Button setColorBlueButton;
    @FXML public Button setColorYellowButton;
    @FXML public Button setColorRedButton;
    @FXML public Button setColorGreenButton;
    @FXML public Text nextPlayerNameText;
    @FXML public Text currentPlayerNameText;
    @FXML public Button skipButton;
    @FXML public HBox cardContainer;
    @FXML public HBox discardContainer;
    @FXML public HBox drawContainer;
    @FXML public Text currentNumberText;
    @FXML public Text currentColorText;
    @FXML public Text currentScoreText;
    @FXML public Button settingsButton;

    @FXML private Text gameTitleText;
    @FXML private Text playersTitleText;
    @FXML private Text drawPileTitleText;
    @FXML private Text discardPileTitleText;
    @FXML private Text yourCardsTitleText;
    @FXML private Pane animationLayer;
    @FXML private SettingsController settingsPaneController;

    private Parent parent;
    private Game game;

    private final ScoreboardService scoreboardService;
    private final BotService botService;

    private IngameRenderer renderer;
    private CardAnimationService animationService;
    private IngameListenerManager listenerManager;

    private boolean gameOverHandled;
    private boolean animationRunning;
    private boolean waitingForColor;
    private boolean destroyed;

    private final Runnable languageChangeListener = () -> {
        if (renderer != null && !destroyed) {
            renderer.updateTexts();
            renderer.renderPlayerInformation();
            renderer.renderCurrentCardInformation();
            renderer.renderCurrentScore();
        }
    };

    public IngameController(
            App app,
            GameService gameService,
            Game game,
            ScoreboardService scoreboardService
    ) {
        super(app, gameService);
        this.game = game;
        this.scoreboardService = scoreboardService;

        this.botService = new BotService(
                gameService,
                new BotService.AnimationHandler() {
                    @Override
                    public void animatePlay(
                            Card card,
                            Runnable onFinished
                    ) {
                        animateBotPlay(card, onFinished);
                    }

                    @Override
                    public void animateDraw(
                            int amount,
                            Runnable onFinished
                    ) {
                        animateBotDraw(amount, onFinished);
                    }
                }
        );
    }

    @Override
    public void init() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    Main.class.getResource("view/Ingame.fxml")
            );
            loader.setController(this);
            parent = loader.load();
        } catch (IOException exception) {
            throw new RuntimeException(exception);
        }

        IngameView view = new IngameView(
                leaveIngameButton,
                settingsButton,
                skipButton,
                setColorRedButton,
                setColorGreenButton,
                setColorBlueButton,
                setColorYellowButton,
                cardContainer,
                drawContainer,
                discardContainer,
                animationLayer,
                gameTitleText,
                playersTitleText,
                drawPileTitleText,
                discardPileTitleText,
                yourCardsTitleText,
                currentPlayerNameText,
                nextPlayerNameText,
                currentNumberText,
                currentColorText,
                currentScoreText
        );

        renderer = new IngameRenderer(
                game,
                gameService,
                view,
                this::animateHumanPlay,
                this::drawCard
        );

        animationService = new CardAnimationService(animationLayer);

        listenerManager = new IngameListenerManager(
                game,
                this::onPlayerCardsChanged,
                this::onCurrentPlayerChanged,
                this::onDiscardPileChanged,
                this::checkGameOverImmediate
        );

        Strings.addLanguageChangeListener(languageChangeListener);
        listenerManager.register();

        refreshGameView();

        Platform.runLater(() -> {
            if (!destroyed) {
                refreshGameView();
                playBotIfCurrentPlayerIsBot();
            }
        });
    }

    @Override
    public Parent render() {
        refreshGameView();
        return parent;
    }

    @FXML
    public void initialize() {
        skipButton.setOnAction(event -> skipTurn());

        setColorRedButton.setOnAction(
                event -> setColorAndContinue("red")
        );
        setColorGreenButton.setOnAction(
                event -> setColorAndContinue("green")
        );
        setColorBlueButton.setOnAction(
                event -> setColorAndContinue("blue")
        );
        setColorYellowButton.setOnAction(
                event -> setColorAndContinue("yellow")
        );

        bindManagedToVisible(setColorRedButton);
        bindManagedToVisible(setColorGreenButton);
        bindManagedToVisible(setColorBlueButton);
        bindManagedToVisible(setColorYellowButton);
        bindManagedToVisible(skipButton);

        leaveIngameButton.setOnAction(this::leaveGame);
        settingsButton.setOnAction(
                event -> settingsPaneController.open()
        );

        hideSkipButton();
        hideColorButtons();
    }

    private void bindManagedToVisible(Button button) {
        button.managedProperty().bind(button.visibleProperty());
    }

    private void onPlayerCardsChanged() {
        if (destroyed) {
            return;
        }

        SoundService.playCardDraw();
        refreshGameView();
        checkGameOverImmediate();
    }

    private void onCurrentPlayerChanged() {
        if (!destroyed) {
            refreshGameView();
        }
    }

    private void onDiscardPileChanged() {
        if (destroyed) {
            return;
        }

        SoundService.playCardPlay();
        refreshGameView();
    }

    private void refreshGameView() {
        if (renderer == null || destroyed) {
            return;
        }

        boolean interactionLocked =
                animationRunning || skipButton.isVisible();

        renderer.refreshAll(
                interactionLocked,
                waitingForColor
        );
    }

    private void skipTurn() {
        if (animationRunning || waitingForColor) {
            return;
        }

        gameService.skip(game);
        hideSkipButton();
        hideColorButtons();
        refreshGameView();
        playBotIfCurrentPlayerIsBot();
    }

    private void drawCard() {
        if (animationRunning
                || waitingForColor
                || skipButton.isVisible()) {
            return;
        }

        Player currentPlayer = game.getCurrentPlayer();

        if (currentPlayer == null
                || !currentPlayer.isIsHuman()) {
            return;
        }

        if (gameService.hasPendingDrawPenalty(game)) {
            int amount = gameService.getPendingDrawPenalty(game);

            animationRunning = true;
            refreshGameView();

            animateDrawCards(amount, () -> {
                gameService.acceptDrawPenalty(game, currentPlayer);
                animationRunning = false;
                refreshGameView();
                playBotIfCurrentPlayerIsBot();
            });

            return;
        }

        animationRunning = true;
        refreshGameView();

        animateDrawCards(1, () -> {
            gameService.drawCard(currentPlayer);
            animationRunning = false;
            showSkipButton();
            refreshGameView();
        });
    }

    private void animateHumanPlay(Node cardNode, Card card) {
        if (animationRunning || waitingForColor) {
            return;
        }

        animationRunning = true;
        refreshGameView();

        Node discardTarget =
                discardContainer
                        .getChildren()
                        .isEmpty()
                        ? discardContainer
                        : discardContainer
                        .getChildren()
                        .getFirst();

        animationService.animateMovement(
                cardNode,
                discardTarget,
                () -> {
                    animationRunning = false;
                    playCard(card);
                }
        );
    }

    private void playCard(Card card) {
        Player player = game.getCurrentPlayer();

        if (player == null
                || !player.isIsHuman()
                || gameService.cantPlayCard(game, card)) {
            refreshGameView();
            return;
        }

        gameService.playCard(game, player, card);
        hideSkipButton();
        checkGameOverImmediate();

        if (gameOverHandled) {
            return;
        }

        if ("wildcard".equals(card.getType())) {
            waitingForColor = true;
            showColorButtons();
            refreshGameView();
            return;
        }

        waitingForColor = false;
        hideColorButtons();
        refreshGameView();
        playBotIfCurrentPlayerIsBot();
    }

    private void playBotIfCurrentPlayerIsBot() {
        Player currentPlayer = game.getCurrentPlayer();

        if (destroyed
                || currentPlayer == null
                || currentPlayer.isIsHuman()
                || gameOverHandled
                || waitingForColor) {
            return;
        }

        botService.playBotTurn(game, currentPlayer);
    }

    private void animateBotPlay(
            Card card,
            Runnable onFinished
    ) {
        Node source = firstChild(cardContainer);
        animationRunning = true;
        refreshGameView();

        animationService.animateMovement(
                source,
                discardContainer,
                () -> {
                    animationRunning = false;
                    onFinished.run();
                    refreshGameView();
                    checkGameOverImmediate();
                    playBotIfCurrentPlayerIsBot();
                }
        );
    }

    private void animateBotDraw(
            int amount,
            Runnable onFinished
    ) {
        animationRunning = true;
        refreshGameView();

        animateDrawCards(amount, () -> {
            animationRunning = false;
            onFinished.run();
            refreshGameView();
            checkGameOverImmediate();
            playBotIfCurrentPlayerIsBot();
        });
    }

    private void animateDrawCards(
            int amount,
            Runnable onFinished
    ) {
        if (amount <= 0) {
            onFinished.run();
            return;
        }

        animationService.animateMovement(
                firstChild(drawContainer),
                cardContainer,
                () -> animateDrawCards(
                        amount - 1,
                        onFinished
                )
        );
    }

    private Node firstChild(HBox container) {
        if (container == null
                || container.getChildren().isEmpty()) {
            return null;
        }

        return container.getChildren().getFirst();
    }

    private void setColorAndContinue(String color) {
        if (animationRunning || !waitingForColor) {
            return;
        }

        Player wildcardPlayer = game.getCurrentPlayer();
        if (wildcardPlayer == null) {
            return;
        }

        switch (color) {
            case "red" -> gameService.setColorRed(game);
            case "green" -> gameService.setColorGreen(game);
            case "blue" -> gameService.setColorBlue(game);
            case "yellow" -> gameService.setColorYellow(game);
            default -> {
                return;
            }
        }

        game.setCurrentPlayer(
                gameService.getNextPlayer(game, wildcardPlayer)
        );

        waitingForColor = false;
        hideColorButtons();
        refreshGameView();
        playBotIfCurrentPlayerIsBot();
    }

    private void checkGameOverImmediate() {
        if (destroyed || gameOverHandled) {
            return;
        }

        for (Player winner : game.getPlayers()) {
            if (!winner.getCards().isEmpty()) {
                continue;
            }

            gameOverHandled = true;
            game.setWinner(winner);
            game.setGameState("Finished");

            for (Player player : game.getPlayers()) {
                if (player.isIsHuman()) {
                    scoreboardService.recordResult(
                            player.getName(),
                            player == winner
                    );
                }
            }

            Platform.runLater(() -> {
                if (!destroyed) {
                    app.showResult();
                }
            });

            return;
        }
    }

    private void hideColorButtons() {
        setColorRedButton.setVisible(false);
        setColorGreenButton.setVisible(false);
        setColorBlueButton.setVisible(false);
        setColorYellowButton.setVisible(false);
    }

    private void showColorButtons() {
        setColorRedButton.setVisible(true);
        setColorGreenButton.setVisible(true);
        setColorBlueButton.setVisible(true);
        setColorYellowButton.setVisible(true);
        hideSkipButton();
    }

    private void hideSkipButton() {
        skipButton.setVisible(false);
    }

    private void showSkipButton() {
        skipButton.setVisible(true);
    }

    private void leaveGame(ActionEvent event) {
        if (!animationRunning) {
            app.showSetup();
        }
    }

    @Override
    public void destroy() {
        destroyed = true;

        botService.shutdown();
        Strings.removeLanguageChangeListener(languageChangeListener);

        if (listenerManager != null) {
            listenerManager.destroy();
            listenerManager = null;
        }

        if (animationService != null) {
            animationService.destroy();
            animationService = null;
        }

        if (settingsPaneController != null) {
            settingsPaneController.destroy();
        }

        renderer = null;
        parent = null;
        game = null;

        super.destroy();
    }
}