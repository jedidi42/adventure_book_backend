package com.example.adventure.controller;

// REST controller for game APIs.

import com.example.adventure.dto.GameChoiceRequest;
import com.example.adventure.dto.GameStartRequest;
import com.example.adventure.dto.GameStateResponse;
import com.example.adventure.dto.SavedGameSummary;
import com.example.adventure.service.GameService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/games")
public class GameController {
	private final GameService gameService;

	public GameController(GameService gameService) {
		this.gameService = gameService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public GameStateResponse start(@RequestBody GameStartRequest request) {
		return gameService.start(request);
	}

	@GetMapping("/{gameId}")
	public GameStateResponse get(@PathVariable String gameId) {
		return gameService.get(gameId);
	}

	@PostMapping("/{gameId}/choices")
	public GameStateResponse choose(@PathVariable String gameId, @RequestBody GameChoiceRequest request) {
		return gameService.choose(gameId, request);
	}

	@PostMapping("/{gameId}/save")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void save(@PathVariable String gameId) {
		gameService.save(gameId);
	}

	@GetMapping("/{gameId}/save")
	public GameStateResponse loadSaved(@PathVariable String gameId) {
		return gameService.loadSaved(gameId);
	}

	@GetMapping("/saves")
	public List<SavedGameSummary> listSaves() {
		return gameService.listSavedGames();
	}
}
