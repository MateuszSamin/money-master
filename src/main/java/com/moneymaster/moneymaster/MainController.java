package com.moneymaster.moneymaster;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import java.util.Arrays;
import java.util.List;
import java.io.IOException;

public class MainController {
    private static class Option {
        final String name;
        final int cost;
        Option(String name, int cost) { this.name = name; this.cost = cost; }
    }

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

    private final GameStorage storage = new GameStorage();
    private GameState state;
    private String currentQuestion;
    private EventType currentEventType;

    public void setGameState(GameState state) {
        this.state = state;
        userName.setText("Witaj " + state.getPlayerName());
        startGame();
    }

    private void startGame() {
        refreshStats();
        showEvent("Telefon się zepsuł!", "Wybierz opcję naprawy:", EventType.SIMPLE,
                Arrays.asList(new Option("Tania naprawa", -100),
                        new Option("Solidna naprawa", -500)));
        addNotification("Awaria telefonu!");
    }

    @FXML
    private void onSave() {
        try {
            storage.save(state);
            addNotification("Gra zapisana");
        } catch (IOException exception) {
            addNotification("Nie udało się zapisać gry");
        }
    }

    private void refreshStats() {
        balanceLabel.setText(state.getBalance() + " zł");
        goalLabel.setText(state.getGoal() + " zł");
        daysLabel.setText(state.getRemainingRounds() + " dni");
    }

    private void showEvent(String title, String subtitle, EventType type, List<Option> options) {
        currentQuestion = title;
        currentEventType = type;

        eventTitle.setText(title);
        eventSubtitle.setText(subtitle);
        optionsBox.getChildren().clear();
        for (Option option : options) {
            optionsBox.getChildren().add(createOptionRow(option));
        }
    }

    private HBox createOptionRow(Option option) {
        Label name = new Label(option.name);
        name.getStyleClass().add("option-name");

        Label cost = new Label("Kwota: " + option.cost + " zł");
        cost.getStyleClass().add("option-cost");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox row = new HBox(name, spacer, cost);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("option-row");
        row.setDisable(state.getBalance() + option.cost < 0);
        row.setOnMouseClicked(e -> chooseOption(option));
        return row;
    }

    private void chooseOption(Option option) {
        state.applyChoice(currentQuestion, option.name, currentEventType, option.cost);
        refreshStats();
        addNotification("Wybrano: " + option.name + " (" + option.cost + " zł)");

        eventTitle.setText("Zdarzenie rozwiązane");
        eventSubtitle.setText("Wybrano: " + option.name + ". Czekaj na kolejne zdarzenie.");
        optionsBox.getChildren().clear();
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
