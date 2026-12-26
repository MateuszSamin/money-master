package com.moneymaster.moneymaster;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

import java.io.IOException;

public class LoginController {
    @FXML private Button createNewGameBtn;
    @FXML private TextField nameField;
    @FXML private HBox balanceOptions;
    @FXML private HBox goalOptions;
    @FXML private HBox daysOptions;
    @FXML private Label errorLabel;

    private ToggleGroup balanceGroup;
    private ToggleGroup goalGroup;
    private ToggleGroup daysGroup;

    @FXML
    private void initialize() {
        balanceGroup = createChoices(balanceOptions, new int[]{2000, 3500, 4500}, " zł");
        goalGroup    = createChoices(goalOptions,    new int[]{300, 700, 1500},   " zł");
        daysGroup    = createChoices(daysOptions,    new int[]{30, 90, 120},      " dni");
    }

    @FXML
    public void onNewGame(ActionEvent actionEvent) {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            errorLabel.setText("Podaj imię gracza.");
            nameField.requestFocus();
            return;
        }

        if(name.length() > 15){
            errorLabel.setText("Podane imię ma zbyt dużo znaków.");
            nameField.requestFocus();
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(
                    LoginController.class.getResource("main-view.fxml"));
            Parent mainView = loader.load();
            MainController controller = loader.getController();

            controller.setGameState(new GameState(name,
                    selectedValue(balanceGroup),
                    selectedValue(goalGroup),
                    selectedValue(daysGroup)));
            createNewGameBtn.getScene().setRoot(mainView);
        } catch (IOException exception) {
            errorLabel.setText("Nie udało się stworzyć nowej gry");
        }
    }

    @FXML
    public void onLoadGame(ActionEvent actionEvent) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    LoginController.class.getResource("load-view.fxml"));
            Parent loadView = loader.load();
            createNewGameBtn.getScene().setRoot(loadView);
        } catch (IOException exception) {
            errorLabel.setText("Nie udało się otworzyć listy zapisów");
        }
    }

    @FXML
    public void onQuit(ActionEvent actionEvent) {
        Platform.exit();
    }

    private ToggleGroup createChoices(HBox box, int[] values, String suffix) {
        ToggleGroup group = new ToggleGroup();

        for (int value : values) {
            ToggleButton button = new ToggleButton(value + suffix);
            button.setUserData(value);
            button.setToggleGroup(group);
            button.getStyleClass().add("choice-button");
            button.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(button, Priority.ALWAYS);
            box.getChildren().add(button);
        }

        group.selectToggle(group.getToggles().get(0));

        group.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {
            if (newToggle == null) {
                group.selectToggle(oldToggle);
            }
        });

        return group;
    }

    private int selectedValue(ToggleGroup group) {
        return (int) group.getSelectedToggle().getUserData();
    }
}