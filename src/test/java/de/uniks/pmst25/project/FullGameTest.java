package de.uniks.pmst25.project;

import de.uniks.pmst25.project.model.Card;
import de.uniks.pmst25.project.model.Game;
import de.uniks.pmst25.project.model.Player;
import de.uniks.pmst25.project.util.Language;
import de.uniks.pmst25.project.util.Strings;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Slider;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

public class FullGameTest extends ApplicationTest {

    private App app;
    private Stage stage;

    @Override
    public void start(
            Stage stage
    ) {
        Strings.setCurrentLanguage(
                Language.GERMAN
        );

        this.stage = stage;

        app = new App();
        app.start(stage);
    }

    @Test
    void shouldStartDrawPlayWildcardLeaveAndRestart()
            throws Exception {

        Assertions.assertEquals(
                Strings.setupStageTitle(),
                stage.getTitle()
        );

        clickOn("#playerName")
                .write("Merlin");

        Slider botSlider =
                lookup("#botSlider")
                        .queryAs(Slider.class);

        interact(() ->
                botSlider.setValue(3)
        );

        app.getGameService()
                .setSeed(42);

        clickOn("#startGameButton");

        WaitForAsyncUtils.waitForFxEvents();

        WaitForAsyncUtils.waitFor(
                5,
                TimeUnit.SECONDS,
                () -> Strings
                        .ingameStageTitle()
                        .equals(
                                stage.getTitle()
                        )
        );

        Assertions.assertEquals(
                Strings.ingameStageTitle(),
                stage.getTitle()
        );

        Game game =
                app.getCurrentGame();

        Assertions.assertNotNull(
                game
        );

        Assertions.assertEquals(
                4,
                game.getPlayers().size()
        );

        Player startPlayer =
                game.getCurrentPlayer();

        Assertions.assertNotNull(
                startPlayer
        );

        Assertions.assertEquals(
                "Merlin",
                startPlayer.getName()
        );

        Assertions.assertTrue(
                startPlayer.isIsHuman()
        );

        Assertions.assertEquals(
                "Playing",
                game.getGameState()
        );

        testDrawingCard(
                game,
                startPlayer
        );

        waitUntilHumanTurn(
                game
        );

        testWildcardAndColorSelection(
                game
        );

        clickOn(
                "#leaveIngameButton"
        );

        WaitForAsyncUtils.waitForFxEvents();

        WaitForAsyncUtils.waitFor(
                5,
                TimeUnit.SECONDS,
                () -> Strings
                        .setupStageTitle()
                        .equals(
                                stage.getTitle()
                        )
        );

        Assertions.assertEquals(
                Strings.setupStageTitle(),
                stage.getTitle()
        );

        startSecondGame();
    }

    private void testDrawingCard(
            Game game,
            Player player
    ) throws Exception {

        int cardsBeforeDrawing =
                player.getCards().size();

        HBox drawContainer =
                lookup("#drawContainer")
                        .queryAs(HBox.class);

        Assertions.assertFalse(
                drawContainer
                        .getChildren()
                        .isEmpty()
        );

        clickOn(
                drawContainer
                        .getChildren()
                        .getFirst()
        );

        WaitForAsyncUtils.waitFor(
                5,
                TimeUnit.SECONDS,
                () -> player
                        .getCards()
                        .size()
                        == cardsBeforeDrawing + 1
        );

        Assertions.assertEquals(
                cardsBeforeDrawing + 1,
                player.getCards().size()
        );

        Button skipButton =
                lookup("#skipButton")
                        .queryButton();

        WaitForAsyncUtils.waitFor(
                5,
                TimeUnit.SECONDS,
                skipButton::isVisible
        );

        Assertions.assertTrue(
                skipButton.isVisible()
        );

        clickOn(
                skipButton
        );

        WaitForAsyncUtils.waitForFxEvents();
    }

    private void waitUntilHumanTurn(
            Game game
    ) throws Exception {

        WaitForAsyncUtils.waitFor(
                20,
                TimeUnit.SECONDS,
                () -> {
                    Player currentPlayer =
                            game.getCurrentPlayer();

                    return currentPlayer != null
                            && currentPlayer
                            .isIsHuman();
                }
        );

        Assertions.assertNotNull(
                game.getCurrentPlayer()
        );

        Assertions.assertTrue(
                game.getCurrentPlayer()
                        .isIsHuman()
        );
    }

    private void testWildcardAndColorSelection(
            Game game
    ) throws Exception {

        Player humanPlayer =
                game.getCurrentPlayer();

        Assertions.assertNotNull(
                humanPlayer
        );

        Assertions.assertTrue(
                humanPlayer.isIsHuman()
        );

        Card wildcard =
                new Card()
                        .setColor("black")
                        .setValue(13)
                        .setType("wildcard");

        int cardsBeforeAdding =
                humanPlayer
                        .getCards()
                        .size();

        interact(() ->
                humanPlayer.withCards(
                        wildcard
                )
        );

        WaitForAsyncUtils.waitForFxEvents();

        WaitForAsyncUtils.waitFor(
                5,
                TimeUnit.SECONDS,
                () -> humanPlayer
                        .getCards()
                        .size()
                        == cardsBeforeAdding + 1
        );

        HBox cardContainer =
                lookup("#cardContainer")
                        .queryAs(HBox.class);

        WaitForAsyncUtils.waitFor(
                5,
                TimeUnit.SECONDS,
                () -> cardContainer
                        .getChildren()
                        .size()
                        == humanPlayer
                        .getCards()
                        .size()
        );

        AtomicReference<Node> wildcardNode =
                new AtomicReference<>();

        interact(() ->
                wildcardNode.set(
                        cardContainer
                                .getChildren()
                                .getLast()
                )
        );

        Assertions.assertNotNull(
                wildcardNode.get()
        );

        clickOn(
                wildcardNode.get()
        );

        Button yellowButton =
                lookup(
                        "#setColorYellowButton"
                ).queryButton();

        WaitForAsyncUtils.waitFor(
                5,
                TimeUnit.SECONDS,
                yellowButton::isVisible
        );

        Assertions.assertTrue(
                yellowButton.isVisible()
        );

        clickOn(
                yellowButton
        );

        WaitForAsyncUtils.waitForFxEvents();

        Assertions.assertEquals(
                "yellow",
                game.getCurrentColor()
        );
    }

    private void startSecondGame()
            throws Exception {

        clickOn("#playerName")
                .write("Bert");

        Slider botSlider =
                lookup("#botSlider")
                        .queryAs(Slider.class);

        interact(() ->
                botSlider.setValue(3)
        );

        app.getGameService()
                .setSeed(99);

        clickOn(
                "#startGameButton"
        );

        WaitForAsyncUtils.waitForFxEvents();

        WaitForAsyncUtils.waitFor(
                5,
                TimeUnit.SECONDS,
                () -> Strings
                        .ingameStageTitle()
                        .equals(
                                stage.getTitle()
                        )
        );

        Assertions.assertEquals(
                Strings.ingameStageTitle(),
                stage.getTitle()
        );

        Game newGame =
                app.getCurrentGame();

        Assertions.assertNotNull(
                newGame
        );

        Assertions.assertEquals(
                4,
                newGame
                        .getPlayers()
                        .size()
        );

        Assertions.assertEquals(
                "Bert",
                newGame
                        .getCurrentPlayer()
                        .getName()
        );

        Assertions.assertEquals(
                "Playing",
                newGame.getGameState()
        );
    }
}