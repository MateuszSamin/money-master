package com.moneymaster.moneymaster;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.StageStyle;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class LoadController {
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    @FXML private VBox savesBox;
    @FXML private Label messageLabel;

    private final GameStorage storage = new GameStorage();

    @FXML
    private void initialize() {
        refreshList();
    }

    private void refreshList() {
        savesBox.getChildren().clear();
        messageLabel.setText("");
        try {
            List<SavedGame> saves = storage.loadAll();
            if (saves.isEmpty()) {
                messageLabel.setText("Nie masz zapisanych gier.");
            }
            for (SavedGame save : saves) {
                savesBox.getChildren().add(createSaveRow(save));
            }
        } catch (IOException exception) {
            messageLabel.setText("Nie udało się odczytać zapisów.");
        }
    }

    private HBox createSaveRow(SavedGame save) {
        GameState state = save.state();

        Label name = new Label(state.getPlayerName());
        name.getStyleClass().add("option-name");

        Label details = new Label("Pozostało " + state.getRemainingRounds()
                + " z " + state.getTotalRounds() + " dni  •  "
                + save.savedAt().format(DATE_FORMAT));
        details.getStyleClass().add("save-details");

        Label balance = new Label(String.format("%.0f zł", state.getBalance()));
        balance.getStyleClass().add("option-cost");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button deleteBtn = new Button("Usuń");
        deleteBtn.getStyleClass().add("delete-button");
        deleteBtn.setOnAction(e -> confirmDelete(state));
        deleteBtn.addEventHandler(MouseEvent.MOUSE_CLICKED, MouseEvent::consume);

        HBox row = new HBox(14, new VBox(4, name, details), spacer, balance, deleteBtn);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("option-row");
        row.setOnMouseClicked(e -> openGame(state));
        return row;
    }

    private void confirmDelete(GameState state) {
        ButtonType delete = new ButtonType("Usuń zapis", ButtonBar.ButtonData.OTHER);
        ButtonType cancel = new ButtonType("Anuluj", ButtonBar.ButtonData.CANCEL_CLOSE);

        Alert popup = new Alert(Alert.AlertType.CONFIRMATION,
                "Zapisu gracza " + state.getPlayerName() + " nie da się odzyskać.",
                delete, cancel);
        popup.initOwner(savesBox.getScene().getWindow());
        popup.initStyle(StageStyle.TRANSPARENT);
        popup.setHeaderText("Na pewno usunąć ten zapis?");
        popup.setGraphic(null);

        DialogPane pane = popup.getDialogPane();
        pane.getScene().setFill(Color.TRANSPARENT);
        pane.getStylesheets().add(LoadController.class.getResource("style.css").toExternalForm());
        pane.getStyleClass().add("exit-popup");
        pane.lookupButton(delete).getStyleClass().add("primary-button");
        pane.lookupButton(cancel).getStyleClass().add("secondary-button");

        if (popup.showAndWait().orElse(cancel) != delete) {
            return;
        }
        try {
            storage.delete(state);
            refreshList();
        } catch (IOException exception) {
            messageLabel.setText("Nie udało się usunąć zapisu.");
        }
    }

    private void openGame(GameState state) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    LoadController.class.getResource("main-view.fxml"));
            Parent mainView = loader.load();
            MainController controller = loader.getController();
            controller.loadGame(state);
            savesBox.getScene().setRoot(mainView);
        } catch (IOException exception) {
            messageLabel.setText("Nie udało się wczytać gry.");
        }
    }

    @FXML
    private void onBack() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    LoadController.class.getResource("login-view.fxml"));
            Parent loginView = loader.load();
            savesBox.getScene().setRoot(loginView);
        } catch (IOException exception) {
            messageLabel.setText("Nie udało się wrócić do menu.");
        }
    }
}