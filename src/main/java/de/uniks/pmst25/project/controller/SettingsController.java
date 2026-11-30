package de.uniks.pmst25.project.controller;

import de.uniks.pmst25.project.service.ColorMode;
import de.uniks.pmst25.project.service.Colorization;
import de.uniks.pmst25.project.service.SettingsService;
import de.uniks.pmst25.project.util.Strings;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Text;

public class SettingsController {

    @FXML
    private StackPane settingsRoot;

    @FXML
    private Text settingsTitleText;

    @FXML
    private Text themeLabelText;

    @FXML
    private Text gameModeLabelText;

    @FXML
    private Text languageLabelText;

    @FXML
    private Button lightModeButton;

    @FXML
    private Button darkModeButton;

    @FXML
    private Button singleplayerButton;

    @FXML
    private Button multiplayerButton;

    @FXML
    private Button languageButton;

    @FXML
    private Button closeSettingsButton;

    private final Runnable languageChangeListener =
            this::updateTexts;

    @FXML
    public void initialize() {
        settingsRoot.managedProperty()
                .bind(settingsRoot.visibleProperty());

        lightModeButton.setOnAction(event ->
                setColorMode(ColorMode.LIGHT)
        );

        darkModeButton.setOnAction(event ->
                setColorMode(ColorMode.DARK)
        );

        singleplayerButton.setOnAction(event ->
                setMultiplayer(false)
        );

        multiplayerButton.setOnAction(event ->
                setMultiplayer(true)
        );

        languageButton.setOnAction(event ->
                Strings.toggleLanguage()
        );

        closeSettingsButton.setOnAction(event ->
                close()
        );

        Strings.addLanguageChangeListener(
                languageChangeListener
        );

        updateSelection();
        updateTexts();
    }

    public void open() {
        updateSelection();
        updateTexts();
        settingsRoot.setVisible(true);
        settingsRoot.toFront();
    }

    public void close() {
        settingsRoot.setVisible(false);
    }

    public void destroy() {
        Strings.removeLanguageChangeListener(
                languageChangeListener
        );
    }

    private void setColorMode(ColorMode colorMode) {
        Colorization.setCurrentColorMode(colorMode);
        updateSelection();
    }

    private void setMultiplayer(boolean multiplayer) {
        SettingsService.setMultiplayer(multiplayer);
        updateSelection();
    }

    private void updateTexts() {
        settingsTitleText.setText(
                Strings.settings()
        );

        themeLabelText.setText(
                Strings.theme()
        );

        gameModeLabelText.setText(
                Strings.gameMode()
        );

        languageLabelText.setText(
                Strings.language()
        );

        lightModeButton.setText(
                Strings.light()
        );

        darkModeButton.setText(
                Strings.dark()
        );

        singleplayerButton.setText(
                Strings.singleplayer()
        );

        multiplayerButton.setText(
                Strings.multiplayer()
        );

        languageButton.setText(
                Strings.currentLanguageName()
        );

        closeSettingsButton.setText(
                Strings.back()
        );
    }

    private void updateSelection() {
        setSelected(
                lightModeButton,
                Colorization.getCurrentColorMode()
                        == ColorMode.LIGHT
        );

        setSelected(
                darkModeButton,
                Colorization.getCurrentColorMode()
                        == ColorMode.DARK
        );

        setSelected(
                singleplayerButton,
                !SettingsService.isMultiplayer()
        );

        setSelected(
                multiplayerButton,
                SettingsService.isMultiplayer()
        );
    }

    private void setSelected(
            Button button,
            boolean selected
    ) {
        button.getStyleClass().remove(
                "selected-setting"
        );

        if (selected) {
            button.getStyleClass().add(
                    "selected-setting"
            );
        }
    }
}