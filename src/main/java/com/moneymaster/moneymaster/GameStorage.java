package com.moneymaster.moneymaster;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class GameStorage {
    private static final Path SAVES_DIR = Path.of("saves");

    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public void save(GameState state) throws IOException {
        Files.createDirectories(SAVES_DIR);
        Path file = SAVES_DIR.resolve(state.getId() + ".json");
        Files.writeString(file, gson.toJson(state));
    }
}