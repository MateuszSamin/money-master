package com.moneymaster.moneymaster;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.StageStyle;

import java.io.IOException;

public class MainController {
    private static final String GAME_SAVED = "Gra zapisana";
    private static final String GAME_LOADED = "Gra wczytana";

    @FXML Label userName;
    @FXML Label balanceLabel;
    @FXML Label goalLabel;
    @FXML Label daysLabel;
    @FXML Label eventTitle;
    @FXML Label eventSubtitle;
    @FXML VBox optionsBox;
    @FXML VBox notificationsBox;
    @FXML Button saveBtn;
    @FXML Button exitBtn;
    @FXML HBox timeBox;
    @FXML Label timeLabel;

    private Player player;

    public void setGameState(GameState state) throws IOException {
        player = new Player(state);
        userName.setText("Witaj " + state.getPlayerName());
        refreshView();
    }

    public void loadGame(GameState state) throws IOException {
        setGameState(state);
        addNotification(GAME_LOADED);
    }

    private void refreshView() {
        refreshStats();
        if (player.isGameOver()) {
            showGameOver();
        } else {
            showEvent(player.getCurrentEvent());
        }
    }

    private void refreshStats() {
        GameState state = player.getState();
        balanceLabel.setText(formatMoney(state.getBalance()));
        goalLabel.setText(formatMoney(state.getGoal()));
        daysLabel.setText(state.getRemainingRounds() + " dni");
        refreshTime(state);
    }

    private void refreshTime(GameState state) {
        timeBox.getChildren().clear();
        for (int i = 0; i < GameState.MAX_TIME_POINTS; i++) {
            Circle dot = new Circle(6);
            dot.getStyleClass().add(i < state.getTimePoints() ? "time-dot" : "time-dot-used");
            timeBox.getChildren().add(dot);
        }
        timeLabel.setText("Nowy tydzień za: " + state.getDaysToNewWeek() + " dni");
    }

    private void showEvent(GameEvent.Scenario event) {
        eventTitle.setText(event.title());
        eventSubtitle.setText(event.question());
        optionsBox.getChildren().clear();
        for (GameEvent.Answer answer : event.answers()) {
            optionsBox.getChildren().add(createOptionRow(answer));
        }
        addNotification(event.title());
    }

    private void showGameOver() {
        GameState state = player.getState();
        String balance = formatMoney(state.getBalance());
        String goal = formatMoney(state.getGoal());

        if (state.isBankrupt()) {
            eventTitle.setText("Bankructwo!");
            eventSubtitle.setText("Do zapłaty zabrakło Ci "
                    + formatMoney(-state.getBalance()) + ".");
            addNotification("Koniec gry");
        } else if (player.isGoalReached()) {
            eventTitle.setText("Wygrana! Cel osiągnięty");
            eventSubtitle.setText("Masz " + balance + ", a Twój cel to " + goal + ".");
            addNotification("Wygrana!");
        } else {
            double missing = state.getGoal() - state.getBalance();
            eventTitle.setText("Tym razem się nie udało");
            eventSubtitle.setText("Masz " + balance + ", do celu zabrakło " + formatMoney(missing) + ".");
            addNotification("Koniec gry");
        }
        optionsBox.getChildren().clear();
    }

    private HBox createOptionRow(GameEvent.Answer answer) {
        Label name = new Label(answer.text());
        name.getStyleClass().add("option-name");

        Label amount = new Label(formatAmount(answer.amount()));
        amount.getStyleClass().add("option-cost");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox row = new HBox(12, name, spacer);
        if (answer.timeCost() > 0) {
            Label time = new Label("Czas: " + answer.timeCost());
            time.getStyleClass().add("option-time");
            row.getChildren().add(time);
        }
        row.getChildren().add(amount);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("option-row");
        row.setDisable(!player.canAfford(answer));
        row.setOnMouseClicked(e -> chooseOption(answer));
        return row;
    }

    private void chooseOption(GameEvent.Answer answer) {
        player.choose(answer);
        addNotification(answer.text() + " (" + formatAmount(answer.amount()) + ")");

        if (player.getState().isNewWeek()) {
            addNotification("Jedzenie i rachunki (" + formatAmount(-GameState.WEEKLY_COST) + ")");
            if (!player.isGameOver()) {
                addNotification("Nowy tydzień: czas odnowiony");
            }
        }

        if (player.getState().isPayday()) {
            addNotification("Wypłata (" + formatAmount(GameState.MONTHLY_INCOME) + ")");
        }

        refreshView();
    }

    private String formatMoney(double value) {
        return String.format("%.0f zł", value);
    }

    private String formatAmount(int amount) {
        return (amount > 0 ? "+" : "") + amount + " zł";
    }

    @FXML
    private void onSave() {
        saveGame();
    }

    private boolean saveGame() {
        try {
            player.save();
            addNotification(GAME_SAVED);
            return true;
        } catch (IOException exception) {
            addNotification("Nie udało się zapisać gry");
            return false;
        }
    }

    @FXML
    private void onExit() {
        if (isLastNotificationSave()) {
            goToMenu();
        } else {
            showExitPopup();
        }
    }

    private boolean isLastNotificationSave() {
        if (notificationsBox.getChildren().isEmpty()) {
            return false;
        }
        HBox newest = (HBox) notificationsBox.getChildren().get(0);
        Label label = (Label) newest.getChildren().get(1);
        return GAME_SAVED.equals(label.getText()) || GAME_LOADED.equals(label.getText());
    }

    private void showExitPopup() {
        ButtonType saveAndExit = new ButtonType("Zapisz stan gry", ButtonBar.ButtonData.OK_DONE);
        ButtonType exitWithoutSave = new ButtonType("Wyjdź bez zapisu", ButtonBar.ButtonData.OTHER);

        Alert popup = new Alert(Alert.AlertType.CONFIRMATION,
                "Postęp od ostatniego zapisu zostanie utracony.",
                saveAndExit, exitWithoutSave);
        popup.initOwner(exitBtn.getScene().getWindow());
        popup.initStyle(StageStyle.TRANSPARENT);
        popup.setHeaderText("Na pewno chcesz wyjść bez zapisu?");
        popup.setGraphic(null);

        DialogPane pane = popup.getDialogPane();
        pane.getScene().setFill(Color.TRANSPARENT);
        pane.getStylesheets().add(MainController.class.getResource("style.css").toExternalForm());
        pane.getStyleClass().add("exit-popup");
        pane.lookupButton(saveAndExit).getStyleClass().add("primary-button");
        pane.lookupButton(exitWithoutSave).getStyleClass().add("secondary-button");

        ButtonType choice = popup.showAndWait().orElse(null);
        if (choice == exitWithoutSave) {
            goToMenu();
        } else if (choice == saveAndExit && saveGame()) {
            goToMenu();
        }
    }

    private void goToMenu() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    MainController.class.getResource("login-view.fxml"));
            Parent loginView = loader.load();
            exitBtn.getScene().setRoot(loginView);
        } catch (IOException exception) {
            addNotification("Nie udało się wrócić do menu");
        }
    }

    private void addNotification(String text) {
        notificationsBox.getChildren().forEach(node -> {
            Label old = (Label) ((HBox) node).getChildren().get(1);
            if (!old.getStyleClass().contains("notif-text-old")) {
                old.getStyleClass().add("notif-text-old");
            }
        });

        Circle dot = new Circle(6);
        dot.getStyleClass().add("notif-dot");

        Label label = new Label(text);
        label.getStyleClass().add("notif-text");

        HBox item = new HBox(10, dot, label);
        item.setAlignment(Pos.CENTER_LEFT);
        notificationsBox.getChildren().add(0, item);
    }
}