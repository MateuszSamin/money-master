package com.moneymaster.moneymaster;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class GameStorage {
    private static final Path SAVES_DIR = Path.of("saves");

    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public void save(GameState state) throws IOException {
        Files.createDirectories(SAVES_DIR);
        Path file = SAVES_DIR.resolve(state.getId() + ".json");
        Files.writeString(file, gson.toJson(state));
    }

    public void delete(GameState state) throws IOException {
        Files.deleteIfExists(SAVES_DIR.resolve(state.getId() + ".json"));
    }

    public List<SavedGame> loadAll() throws IOException {
        List<SavedGame> saves = new ArrayList<>();
        if (!Files.isDirectory(SAVES_DIR)) {
            return saves;
        }

        try (DirectoryStream<Path> files = Files.newDirectoryStream(SAVES_DIR, "*.json")) {
            for (Path file : files) {
                try {
                    GameState state = gson.fromJson(Files.readString(file), GameState.class);
                    if (state == null || state.getId() == null) {
                        continue;
                    }
                    LocalDateTime savedAt = LocalDateTime.ofInstant(
                            Files.getLastModifiedTime(file).toInstant(), ZoneId.systemDefault());
                    saves.add(new SavedGame(state, savedAt));
                } catch (IOException | JsonParseException exception) {
                    System.err.println("Pominięto uszkodzony zapis: " + file);
                }
            }
        }

        saves.sort(Comparator.comparing(SavedGame::savedAt).reversed());
        return saves;
    }
}