package com.example.adventure.dto;

// DTO for current game state responses.

import com.example.adventure.domain.Section;
import com.example.adventure.domain.enums.GameStatus;

public record GameStateResponse(
	String gameId,
	String bookId,
	int health,
	GameStatus status,
	Section currentSection
) {
}
