package com.moneymaster.moneymaster;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.io.IOException;

public class LoginController {
    @FXML private Button createNewGameBtn;
    @FXML private TextField nameField;
    @FXML private Label errorLabel;

    public void onNewGame(ActionEvent actionEvent) {
        try{
            FXMLLoader loader = new FXMLLoader(
                    LoginController.class.getResource("main-view.fxml")
            );

            Parent mainView = loader.load();
            MainController controller = loader.getController();
            createNewGameBtn.getScene().setRoot(mainView);
            controller.setGameInfo(nameField.getText(), 3200, 500, 20);

        } catch(IOException exception){
            errorLabel.setText("Nie udało się stworzyć nowej gry");
        }
    }

    public void onLoadGame(ActionEvent actionEvent) {
    }
}
