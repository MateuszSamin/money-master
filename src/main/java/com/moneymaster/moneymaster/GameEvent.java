package com.moneymaster.moneymaster;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.function.Predicate;

public class GameEvent {
    private static final int MONEY_PER_TIME_POINT = 50;
    private static final int MIN_DELAY = 2;
    private static final int MAX_DELAY = 6;

    public record Answer(String text, int amount, boolean work, int time, String next, int chance) {
        public int timeCost() {
            int cost = time;
            if (cost == 0 && work && amount > 0) {
                cost = (int) Math.ceil((double) amount / MONEY_PER_TIME_POINT);
            }
            return Math.min(cost, GameState.MAX_TIME_POINTS);
        }
    }

    public record Scenario(EventType type, String title, String question,
                           boolean followUp, List<Answer> answers) {
    }

    public record FollowUp(String title, int round) {
    }

    private final List<Scenario> scenarios;
    private final Random random = new Random();

    public GameEvent() throws IOException {
        this.scenarios = loadScenarios();
    }

    public Scenario draw(List<Choice> history, Predicate<Answer> available) {
        Set<String> seen = titles(history);
        List<Scenario> possible = scenarios.stream()
                .filter(scenario -> !scenario.followUp())
                .filter(scenario -> scenario.type() != EventType.COMPLEX
                        || !seen.contains(scenario.title()))
                .filter(scenario -> scenario.answers().stream().anyMatch(available))
                .toList();
        if (possible.isEmpty()) {
            return null;
        }

        int from = Math.max(0, history.size() - possible.size() / 2);
        Set<String> recent = titles(history.subList(from, history.size()));
        List<Scenario> fresh = possible.stream()
                .filter(scenario -> !recent.contains(scenario.title()))
                .toList();

        List<Scenario> pool = fresh.isEmpty() ? possible : fresh;
        return pool.get(random.nextInt(pool.size()));
    }

    private Set<String> titles(List<Choice> choices) {
        return choices.stream().map(Choice::question).collect(Collectors.toSet());
    }

    public FollowUp rollFollowUp(Answer answer, int currentRound) {
        if (answer.next() == null || random.nextInt(100) >= answer.chance()) {
            return null;
        }
        int delay = MIN_DELAY + random.nextInt(MAX_DELAY - MIN_DELAY + 1);
        return new FollowUp(answer.next(), currentRound + delay);
    }

    public Scenario find(String title) {
        for (Scenario scenario : scenarios) {
            if (scenario.title().equals(title)) {
                return scenario;
            }
        }
        return null;
    }

    private List<Scenario> loadScenarios() throws IOException {
        try (InputStream input = GameEvent.class.getResourceAsStream("events.json")) {
            if (input == null) {
                throw new IOException("Brak pliku events.json");
            }
            Scenario[] loaded = new Gson().fromJson(
                    new InputStreamReader(input, StandardCharsets.UTF_8), Scenario[].class);
            if (loaded == null || loaded.length == 0) {
                throw new IOException("Plik events.json jest pusty");
            }
            Set<String> allTitles = List.of(loaded).stream()
                    .map(Scenario::title).collect(Collectors.toSet());
            for (Scenario scenario : loaded) {
                for (Answer answer : scenario.answers()) {
                    if (answer.next() != null && !allTitles.contains(answer.next())) {
                        System.err.println("events.json: brak zadania \"" + answer.next() + "\"");
                        throw new IOException("Brak zadania: " + answer.next());
                    }
                }
            }

            return List.of(loaded);
        } catch (JsonParseException exception) {
            throw new IOException("Błąd w pliku events.json", exception);
        }
    }
}