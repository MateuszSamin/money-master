package com.moneymaster.moneymaster;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("main-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1320, 640);
        stage.setMinWidth(900);
        stage.setMinHeight(560);
        stage.setTitle("MoneyMaster");
        stage.setScene(scene);
        stage.show();
    }
}
