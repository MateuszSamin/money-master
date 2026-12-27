package com.moneymaster.moneymaster;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class GameState {
    private String id;
    private String playerName;
    private int totalRounds;
    private double goal;
    private int currentRound = 1;
    private double balance;
    private List<Choice> history = new ArrayList<>();
    private GameEvent.Scenario currentEvent;

    private GameState() {
    }

    public GameState(String playerName, double balance, double goal, int totalRounds) {
        this.id = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss-SSS"));
        this.playerName = playerName;
        this.balance = balance;
        this.goal = goal;
        this.totalRounds = totalRounds;
    }

    public void applyChoice(String question, String answer, EventType type, double amount) {
        history.add(new Choice(currentRound, question, answer, type));
        balance += amount;
        currentRound++;
    }

    public int getRemainingRounds() {
        return totalRounds - currentRound + 1;
    }

    public String getId() { return id; }
    public String getPlayerName() { return playerName; }
    public int getTotalRounds() { return totalRounds; }
    public double getGoal() { return goal; }
    public int getCurrentRound() { return currentRound; }
    public double getBalance() { return balance; }
    public List<Choice> getHistory() { return history; }
    public GameEvent.Scenario getCurrentEvent() { return currentEvent; }
    public void setCurrentEvent(GameEvent.Scenario currentEvent) { this.currentEvent = currentEvent; }
}