package com.moneymaster.moneymaster;

import java.time.LocalDateTime;

public record SavedGame(GameState state, LocalDateTime savedAt) {
}