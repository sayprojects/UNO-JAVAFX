package de.uniks.pmst25.project.controller.ingame;

import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.text.Text;

public record IngameView(
        Button leaveButton,
        Button settingsButton,
        Button skipButton,
        Button redButton,
        Button greenButton,
        Button blueButton,
        Button yellowButton,
        HBox handContainer,
        HBox drawContainer,
        HBox discardContainer,
        Pane animationLayer,
        Text gameTitle,
        Text playersTitle,
        Text drawPileTitle,
        Text discardPileTitle,
        Text handTitle,
        Text currentPlayer,
        Text nextPlayer,
        Text currentNumber,
        Text currentColor,
        Text currentScore
) {
}