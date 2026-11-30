package de.uniks.pmst25.project.controller.ingame;

import de.uniks.pmst25.project.Main;
import de.uniks.pmst25.project.controller.subcontroller.CardsSubcontroller;
import de.uniks.pmst25.project.model.Card;
import de.uniks.pmst25.project.model.Game;
import de.uniks.pmst25.project.model.Player;
import de.uniks.pmst25.project.service.GameService;
import de.uniks.pmst25.project.util.Strings;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.paint.Color;

import java.io.IOException;
import java.util.function.BiConsumer;

import static de.uniks.pmst25.project.Constants.COLOR_BLUE;
import static de.uniks.pmst25.project.Constants.COLOR_GREEN;
import static de.uniks.pmst25.project.Constants.COLOR_RED;
import static de.uniks.pmst25.project.Constants.COLOR_YELLOW;

public final class IngameRenderer {

    private final Game game;
    private final GameService gameService;
    private final IngameView view;
    private final BiConsumer<Node, Card> onCardClicked;
    private final Runnable onDrawClicked;

    public IngameRenderer(
            Game game,
            GameService gameService,
            IngameView view,
            BiConsumer<Node, Card> onCardClicked,
            Runnable onDrawClicked
    ) {
        this.game = game;
        this.gameService = gameService;
        this.view = view;
        this.onCardClicked = onCardClicked;
        this.onDrawClicked = onDrawClicked;
    }

    public void refreshAll(
            boolean interactionLocked,
            boolean waitingForColor
    ) {
        updateTexts();
        renderPlayerInformation();
        renderCurrentCardInformation();
        renderHandCards(interactionLocked, waitingForColor);
        renderDrawPile(interactionLocked || waitingForColor);
        renderDiscardPile();
        renderCurrentScore();
    }

    public void updateTexts() {
        view.gameTitle().setText(Strings.appName());
        view.playersTitle().setText(Strings.players());
        view.drawPileTitle().setText(Strings.drawPile());
        view.discardPileTitle().setText(Strings.discardPile());
        view.handTitle().setText(Strings.yourCards());
        view.leaveButton().setText(Strings.leave());
        view.skipButton().setText(Strings.skip());
        view.redButton().setText(Strings.red());
        view.greenButton().setText(Strings.green());
        view.blueButton().setText(Strings.blue());
        view.yellowButton().setText(Strings.yellow());
    }

    public void renderPlayerInformation() {
        Player current = game.getCurrentPlayer();

        if (current == null) {
            view.currentPlayer().setText(Strings.noCurrentPlayer());
            view.nextPlayer().setText(Strings.noNextPlayer());
            return;
        }

        Player next = gameService.getNextPlayer(game, current);

        view.currentPlayer().setText(
                Strings.currentPlayer(current.getName())
        );

        view.nextPlayer().setText(
                next == null
                        ? Strings.noNextPlayer()
                        : Strings.nextPlayer(next.getName())
        );
    }

    public void renderCurrentCardInformation() {
        if (game.getDiscardPile().isEmpty()) {
            view.currentColor().setText(Strings.noCurrentColor());
            view.currentNumber().setText(Strings.noNumber());
            return;
        }

        Card topCard = game.getDiscardPile().getLast();
        String currentColor = game.getCurrentColor();

        view.currentColor().setText(
                Strings.currentColor(
                        Strings.colorName(currentColor)
                )
        );

        view.currentColor().setFill(
                switch (currentColor == null ? "" : currentColor) {
                    case "red" -> Color.web(COLOR_RED);
                    case "blue" -> Color.web(COLOR_BLUE);
                    case "green" -> Color.web(COLOR_GREEN);
                    case "yellow" -> Color.web(COLOR_YELLOW);
                    default -> Color.web("#94a3b8");
                }
        );

        int pendingPenalty = gameService.getPendingDrawPenalty(game);

        if (pendingPenalty > 0) {
            view.currentNumber().setText(
                    Strings.drawPenalty(pendingPenalty)
            );
            return;
        }

        if ("number".equals(topCard.getType())) {
            view.currentNumber().setText(
                    Strings.number(game.getCurrentNumber())
            );
        } else {
            view.currentNumber().setText(
                    Strings.action(
                            Strings.cardType(topCard.getType())
                    )
            );
        }
    }

    public void renderHandCards(
            boolean interactionLocked,
            boolean waitingForColor
    ) {
        view.handContainer().getChildren().clear();

        Player currentPlayer = game.getCurrentPlayer();
        if (currentPlayer == null) {
            return;
        }

        int cardIndex = 0;

        for (Card card : currentPlayer.getCards()) {
            Parent cardView = createCardView(
                    card,
                    !currentPlayer.isIsHuman()
            );

            String safeColor = card.getColor() == null
                    ? "unknown"
                    : card.getColor().replace(" ", "_");

            cardView.setId(
                    "card_" + safeColor
                            + "_" + card.getValue()
                            + "_" + cardIndex++
            );

            if (currentPlayer.isIsHuman()) {
                boolean playable =
                        !interactionLocked
                                && !waitingForColor
                                && !gameService.cantPlayCard(game, card);

                cardView.setDisable(!playable);

                if (playable) {
                    cardView.setOnMouseClicked(
                            event -> onCardClicked.accept(cardView, card)
                    );
                }
            } else {
                cardView.setDisable(true);
            }

            view.handContainer().getChildren().add(cardView);
        }
    }

    public void renderDrawPile(boolean interactionLocked) {
        view.drawContainer().getChildren().clear();

        Parent cardBack = createCardView(null, true);
        Player currentPlayer = game.getCurrentPlayer();

        boolean disabled =
                interactionLocked
                        || currentPlayer == null
                        || !currentPlayer.isIsHuman();

        cardBack.setDisable(disabled);

        if (!disabled) {
            cardBack.setOnMouseClicked(event -> onDrawClicked.run());
        }

        view.drawContainer().getChildren().add(cardBack);
    }

    public void renderDiscardPile() {
        view.discardContainer().getChildren().clear();

        if (game.getDiscardPile().isEmpty()) {
            return;
        }

        Card topCard = game.getDiscardPile().getLast();
        Parent cardView = createCardView(topCard, false);
        cardView.setDisable(true);

        view.discardContainer().getChildren().add(cardView);
    }

    public void renderCurrentScore() {
        StringBuilder text = new StringBuilder();

        for (Player player : game.getPlayers()) {
            text.append(player.getName())
                    .append(": ")
                    .append(Strings.cards(player.getCards().size()))
                    .append(System.lineSeparator());
        }

        view.currentScore().setText(text.toString());
    }

    private Parent createCardView(Card card, boolean back) {
        FXMLLoader loader = new FXMLLoader(
                Main.class.getResource("view/Cards.fxml")
        );

        try {
            Parent parent = loader.load();
            CardsSubcontroller controller = loader.getController();

            if (back) {
                controller.setBackImage();
            } else {
                controller.setCard(card);
            }

            return parent;
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Kartenansicht konnte nicht geladen werden",
                    exception
            );
        }
    }
}