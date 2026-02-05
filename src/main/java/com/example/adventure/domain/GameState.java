package com.example.adventure.domain;

// Domain model for current game state.

import com.example.adventure.domain.enums.GameStatus;

public class GameState {
	private final String id;
	private final String bookId;
	private String currentSectionId;
	private int health;
	private GameStatus status;

	public GameState(String id, String bookId, String currentSectionId, int health, GameStatus status) {
		this.id = id;
		this.bookId = bookId;
		this.currentSectionId = currentSectionId;
		this.health = health;
		this.status = status;
	}

	public String getId() {
		return id;
	}

	public String getBookId() {
		return bookId;
	}

	public String getCurrentSectionId() {
		return currentSectionId;
	}

	public void setCurrentSectionId(String currentSectionId) {
		this.currentSectionId = currentSectionId;
	}

	public int getHealth() {
		return health;
	}

	public void setHealth(int health) {
		this.health = health;
	}

	public GameStatus getStatus() {
		return status;
	}

	public void setStatus(GameStatus status) {
		this.status = status;
	}
}
