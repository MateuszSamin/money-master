package com.moneymaster.moneymaster;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;

public class MainController {
    @FXML Label balanceLabel;
    @FXML Label goalLabel;
    @FXML Label daysLabel;
    @FXML Label eventTitle;
    @FXML Label eventSubtitle;
    @FXML VBox optionsBox;
    @FXML VBox notificationsBox;

    private double balance = 3700;
    private double goal = 700;
    private int days = 10;

    private void refreshStats(){
        balanceLabel.setText(String.valueOf(balance));
        goalLabel.setText(String.valueOf(goal));
        daysLabel.setText(String.valueOf(days));
    }

    @FXML
    private void initialize(){
        refreshStats();
    }
}
