package de.uniks.pmst25.project.controller;

import de.uniks.pmst25.project.App;
import de.uniks.pmst25.project.model.Game;
import de.uniks.pmst25.project.service.GameService;
import javafx.scene.Parent;

import java.io.IOException;

public abstract class Controller {
    App app;
    GameService gameService;

    public Controller(App app, GameService gameService){
        this.app = app;
        this.gameService = gameService;
    }
    public abstract void init();

    public abstract Parent render() ;

    public void destroy(){
        this.app = null;
        this.gameService = null;
    }
}