package com.example.adventure.exception;

// Exception for missing saved games.

public class SaveNotFoundException extends RuntimeException {
	public SaveNotFoundException(String gameId) {
		super("Saved game not found: " + gameId);
	}
}
