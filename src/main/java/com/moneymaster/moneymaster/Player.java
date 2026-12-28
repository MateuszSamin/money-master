package com.moneymaster.moneymaster;

import java.io.IOException;

public class Player {
    private final GameState state;
    private final GameEvent gameEvent = new GameEvent();
    private final GameStorage storage = new GameStorage();

    public Player(GameState state) throws IOException {
        this.state = state;
        if (state.getCurrentEvent() == null) {
            nextEvent();
        }
    }

    public void choose(GameEvent.Answer answer) {
        GameEvent.Scenario event = state.getCurrentEvent();
        state.applyChoice(event.title(), answer, event.type());
        nextEvent();
    }

    private void nextEvent() {
        if (state.getRemainingRounds() <= 0 || state.isBankrupt()) {
            state.setCurrentEvent(null);
        } else {
            state.setCurrentEvent(gameEvent.draw(state.getHistory(), this::canAfford));
        }
    }

    public boolean canAfford(GameEvent.Answer answer) {
        return state.getBalance() + answer.amount() >= 0
                && answer.timeCost() <= state.getTimePoints();
    }

    public boolean isGameOver() {
        return state.getCurrentEvent() == null;
    }

    public boolean isGoalReached() {
        return state.getBalance() >= state.getGoal();
    }

    public void save() throws IOException {
        storage.save(state);
    }

    public GameState getState() { return state; }
    public GameEvent.Scenario getCurrentEvent() { return state.getCurrentEvent(); }
}