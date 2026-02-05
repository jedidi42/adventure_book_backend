package com.example.adventure.persistence.entity;

// JPA entity for saved games.

import com.example.adventure.domain.enums.GameStatus;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "game_saves")
public class GameSaveEntity {
	@Id
	private String gameId;
	private String bookId;
	private String currentSectionId;
	private int health;

	@Enumerated(EnumType.STRING)
	private GameStatus status;

	private Instant savedAt;

	public String getGameId() {
		return gameId;
	}

	public void setGameId(String gameId) {
		this.gameId = gameId;
	}

	public String getBookId() {
		return bookId;
	}

	public void setBookId(String bookId) {
		this.bookId = bookId;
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

	public Instant getSavedAt() {
		return savedAt;
	}

	public void setSavedAt(Instant savedAt) {
		this.savedAt = savedAt;
	}
}
