package de.uniks.pmst25.project.controller.subcontroller;

import de.uniks.pmst25.project.App;
import de.uniks.pmst25.project.model.Card;
import de.uniks.pmst25.project.model.Game;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.net.URL;
import java.util.Objects;

import static de.uniks.pmst25.project.Constants.CARDS_PATH;

public class CardsSubcontroller {

    @FXML
    public ImageView cardImageView;

    private Card card;

    public void setCard(Card card) {
        this.card = card;
        String fileName;

        if (card.getValue() == 13) {
            fileName = "wildchange.png"; // Wildcard
        } else if (card.getValue() == 10) {
            fileName = card.getColor() + "skip.png"; // Skip
        } else if (card.getValue() == 11) {
            fileName = card.getColor() + "reverse.png"; // Reverse
        } else if (card.getValue() == 12) {
            fileName = card.getColor() + "draw2.png"; // Draw Two
        } else {
            fileName = card.getColor() + card.getValue() + ".png";
        }

        // load png files
        URL imgUrl = getClass().getResource(CARDS_PATH + fileName);
        cardImageView.setImage(new Image(imgUrl.toExternalForm()));

    }

    public void setBackImage() {
        URL imgUrl = getClass().getResource(CARDS_PATH + "back.png");
        cardImageView.setImage(new Image(imgUrl.toExternalForm()));
    }
}