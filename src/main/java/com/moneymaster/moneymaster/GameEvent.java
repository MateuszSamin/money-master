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

public class GameEvent {
    public record Answer(String text, int amount) {
    }

    public record Scenario(EventType type, String title, String question, List<Answer> answers) {
    }

    private final List<Scenario> scenarios;
    private final Random random = new Random();

    public GameEvent() throws IOException {
        this.scenarios = loadScenarios();
    }

    public Scenario draw(List<Choice> history, double balance) {
        List<Scenario> possible = scenarios.stream()
                .filter(scenario -> scenario.answers().stream()
                        .anyMatch(answer -> balance + answer.amount() >= 0))
                .toList();
        if (possible.isEmpty()) {
            return null;
        }

        int from = Math.max(0, history.size() - scenarios.size() / 2);
        Set<String> recent = history.subList(from, history.size()).stream()
                .map(Choice::question)
                .collect(Collectors.toSet());
        List<Scenario> fresh = possible.stream()
                .filter(scenario -> !recent.contains(scenario.title()))
                .toList();

        List<Scenario> pool = fresh.isEmpty() ? possible : fresh;
        return pool.get(random.nextInt(pool.size()));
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
            return List.of(loaded);
        } catch (JsonParseException exception) {
            throw new IOException("Błąd w pliku events.json", exception);
        }
    }
}