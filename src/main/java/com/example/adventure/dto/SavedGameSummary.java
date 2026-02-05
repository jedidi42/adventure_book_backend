package com.example.adventure.dto;

// DTO for saved game list entries.

import com.example.adventure.domain.enums.GameStatus;
import java.time.Instant;

public record SavedGameSummary(
	String gameId,
	String bookId,
	String currentSectionId,
	int health,
	GameStatus status,
	Instant savedAt
) {
}
