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

        GameEvent.FollowUp followUp = gameEvent.rollFollowUp(answer, state.getCurrentRound());
        if (followUp != null) {
            state.addFollowUp(followUp);
        }
        nextEvent();
    }

    private void nextEvent() {
        if (state.getRemainingRounds() <= 0 || state.isBankrupt()) {
            state.setCurrentEvent(null);
            return;
        }

        GameEvent.FollowUp due = state.takeDueFollowUp();
        GameEvent.Scenario next = due == null ? null : gameEvent.find(due.title());
        if (next == null) {
            next = gameEvent.draw(state.getHistory(), this::hasResources);
        }
        state.setCurrentEvent(next);
    }

    private boolean hasResources(GameEvent.Answer answer) {
        return state.getBalance() + answer.amount() >= 0 && hasTime(answer);
    }

    private boolean hasTime(GameEvent.Answer answer) {
        return answer.timeCost() <= state.getTimePoints();
    }

    public boolean canAfford(GameEvent.Answer answer) {
        if (hasResources(answer)) {
            return true;
        }
        GameEvent.Scenario event = state.getCurrentEvent();
        return event.followUp()
                && event.answers().stream().noneMatch(this::hasResources)
                && hasTime(answer);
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