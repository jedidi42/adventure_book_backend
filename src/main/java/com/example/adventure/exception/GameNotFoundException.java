package com.example.adventure.exception;

// Exception for missing games.

public class GameNotFoundException extends RuntimeException {
	public GameNotFoundException(String gameId) {
		super("Game not found: " + gameId);
	}
}
