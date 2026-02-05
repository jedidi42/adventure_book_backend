package com.example.adventure.service;

// Core game engine and save/load logic.

import com.example.adventure.domain.Book;
import com.example.adventure.domain.Consequence;
import com.example.adventure.domain.GameState;
import com.example.adventure.domain.Option;
import com.example.adventure.domain.Section;
import com.example.adventure.domain.enums.ConsequenceType;
import com.example.adventure.domain.enums.GameStatus;
import com.example.adventure.domain.enums.SectionType;
import com.example.adventure.dto.GameChoiceRequest;
import com.example.adventure.dto.GameStartRequest;
import com.example.adventure.dto.GameStateResponse;
import com.example.adventure.dto.SavedGameSummary;
import com.example.adventure.exception.BookNotFoundException;
import com.example.adventure.exception.GameNotFoundException;
import com.example.adventure.exception.InvalidChoiceException;
import com.example.adventure.exception.SaveNotFoundException;
import com.example.adventure.persistence.BookEntityRepository;
import com.example.adventure.persistence.BookMapper;
import com.example.adventure.persistence.GameSaveRepository;
import com.example.adventure.persistence.entity.GameSaveEntity;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class GameService {
	private static final int DEFAULT_HEALTH = 100;

	private final BookEntityRepository bookEntityRepository;
	private final GameSaveRepository gameSaveRepository;
	private final Map<String, GameState> games = new ConcurrentHashMap<>();

	public GameService(BookEntityRepository bookEntityRepository, GameSaveRepository gameSaveRepository) {
		this.bookEntityRepository = bookEntityRepository;
		this.gameSaveRepository = gameSaveRepository;
	}

	public GameStateResponse start(GameStartRequest request) {
		if (request == null || request.bookId() == null || request.bookId().isBlank()) {
			throw new InvalidChoiceException("bookId is required");
		}
		Book book = loadBookOrThrow(request.bookId());
		if (!book.isValid()) {
			throw new InvalidChoiceException("Book is invalid: " + request.bookId());
		}
		Section begin = findBeginSection(book);
		String gameId = UUID.randomUUID().toString();
		GameState gameState = new GameState(gameId, book.getId(), begin.getId(), DEFAULT_HEALTH, GameStatus.IN_PROGRESS);
		games.put(gameId, gameState);
		return buildResponse(gameState, book);
	}

	public GameStateResponse get(String gameId) {
		GameState gameState = games.get(gameId);
		if (gameState == null) {
			throw new GameNotFoundException(gameId);
		}
		Book book = loadBookOrThrow(gameState.getBookId());
		return buildResponse(gameState, book);
	}

	public GameStateResponse choose(String gameId, GameChoiceRequest request) {
		GameState gameState = games.get(gameId);
		if (gameState == null) {
			throw new GameNotFoundException(gameId);
		}
		if (gameState.getStatus() != GameStatus.IN_PROGRESS) {
			throw new InvalidChoiceException("Game is not in progress: " + gameId);
		}

		Book book = loadBookOrThrow(gameState.getBookId());
		Map<String, Section> sectionsById = mapSectionsById(book);
		Section currentSection = sectionsById.get(gameState.getCurrentSectionId());
		if (currentSection == null) {
			throw new InvalidChoiceException("Current section not found");
		}

		Option option = resolveOption(currentSection.getOptions(), request);
		applyConsequence(gameState, option.getConsequence());

		String nextId = option.getGotoId();
		Section nextSection = sectionsById.get(nextId);
		if (nextSection == null) {
			throw new InvalidChoiceException("Next section not found: " + nextId);
		}

		gameState.setCurrentSectionId(nextSection.getId());
		gameState.setStatus(resolveStatus(gameState, nextSection));
		return buildResponse(gameState, book);
	}

	public void save(String gameId) {
		GameState gameState = games.get(gameId);
		if (gameState == null) {
			throw new GameNotFoundException(gameId);
		}
		GameSaveEntity save = new GameSaveEntity();
		save.setGameId(gameState.getId());
		save.setBookId(gameState.getBookId());
		save.setCurrentSectionId(gameState.getCurrentSectionId());
		save.setHealth(gameState.getHealth());
		save.setStatus(gameState.getStatus());
		save.setSavedAt(Instant.now());
		gameSaveRepository.save(save);
	}

	public GameStateResponse loadSaved(String gameId) {
		GameSaveEntity saved = gameSaveRepository.findById(gameId)
			.orElseThrow(() -> new SaveNotFoundException(gameId));
		Book book = loadBookOrThrow(saved.getBookId());
		GameState gameState = new GameState(
			saved.getGameId(),
			saved.getBookId(),
			saved.getCurrentSectionId(),
			saved.getHealth(),
			saved.getStatus()
		);
		games.put(gameState.getId(), gameState);
		return buildResponse(gameState, book);
	}

	public List<SavedGameSummary> listSavedGames() {
		return gameSaveRepository.findAllByOrderBySavedAtDesc().stream()
			.map(save -> new SavedGameSummary(
				save.getGameId(),
				save.getBookId(),
				save.getCurrentSectionId(),
				save.getHealth(),
				save.getStatus(),
				save.getSavedAt()
			))
			.toList();
	}

	private Section findBeginSection(Book book) {
		for (Section section : book.getSections()) {
			if (section != null && section.getType() == SectionType.BEGIN) {
				return section;
			}
		}
		throw new InvalidChoiceException("Book has no BEGIN section");
	}

	private Map<String, Section> mapSectionsById(Book book) {
		Map<String, Section> map = new HashMap<>();
		for (Section section : book.getSections()) {
			if (section != null && section.getId() != null) {
				map.put(section.getId(), section);
			}
		}
		return map;
	}

	private Option resolveOption(List<Option> options, GameChoiceRequest request) {
		if (options == null || options.isEmpty()) {
			throw new InvalidChoiceException("No options available");
		}
		if (request == null) {
			throw new InvalidChoiceException("Choice is required");
		}

		Integer optionIndex = request.optionIndex();
		if (optionIndex != null) {
			if (optionIndex < 0 || optionIndex >= options.size()) {
				throw new InvalidChoiceException("optionIndex is out of range");
			}
			return options.get(optionIndex);
		}

		String gotoId = request.gotoId();
		if (gotoId != null && !gotoId.isBlank()) {
			for (Option option : options) {
				if (option != null && gotoId.equals(option.getGotoId())) {
					return option;
				}
			}
			throw new InvalidChoiceException("gotoId does not match any option");
		}

		throw new InvalidChoiceException("Provide optionIndex or gotoId");
	}

	private void applyConsequence(GameState gameState, Consequence consequence) {
		if (consequence == null || consequence.getType() == null) {
			return;
		}
		int delta = parseConsequenceValue(consequence.getValue());
		if (consequence.getType() == ConsequenceType.LOSE_HEALTH) {
			gameState.setHealth(gameState.getHealth() - delta);
		} else if (consequence.getType() == ConsequenceType.GAIN_HEALTH) {
			gameState.setHealth(gameState.getHealth() + delta);
		}
	}

	private int parseConsequenceValue(String value) {
		if (value == null || value.isBlank()) {
			return 0;
		}
		try {
			return Integer.parseInt(value.trim());
		} catch (NumberFormatException ex) {
			return 0;
		}
	}

	private GameStatus resolveStatus(GameState gameState, Section nextSection) {
		if (gameState.getHealth() <= 0) {
			return GameStatus.DEAD;
		}
		if (nextSection.getType() == SectionType.END) {
			return GameStatus.FINISHED;
		}
		return GameStatus.IN_PROGRESS;
	}

	private GameStateResponse buildResponse(GameState gameState, Book book) {
		Section section = mapSectionsById(book).get(gameState.getCurrentSectionId());
		return new GameStateResponse(
			gameState.getId(),
			gameState.getBookId(),
			gameState.getHealth(),
			gameState.getStatus(),
			section
		);
	}

	private Book loadBookOrThrow(String bookId) {
		return bookEntityRepository.findById(bookId)
			.map(BookMapper::toDomain)
			.orElseThrow(() -> new BookNotFoundException(bookId));
	}
}
