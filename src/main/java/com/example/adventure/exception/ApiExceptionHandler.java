package com.example.adventure.exception;

// Maps exceptions to API error responses.

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

	@ExceptionHandler(BookNotFoundException.class)
	public ResponseEntity<Map<String, String>> handleBookNotFound(BookNotFoundException exception) {
		return ResponseEntity.status(HttpStatus.NOT_FOUND)
			.body(Map.of("error", exception.getMessage()));
	}

	@ExceptionHandler(GameNotFoundException.class)
	public ResponseEntity<Map<String, String>> handleGameNotFound(GameNotFoundException exception) {
		return ResponseEntity.status(HttpStatus.NOT_FOUND)
			.body(Map.of("error", exception.getMessage()));
	}

	@ExceptionHandler(InvalidChoiceException.class)
	public ResponseEntity<Map<String, String>> handleInvalidChoice(InvalidChoiceException exception) {
		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
			.body(Map.of("error", exception.getMessage()));
	}

	@ExceptionHandler(SaveNotFoundException.class)
	public ResponseEntity<Map<String, String>> handleSaveNotFound(SaveNotFoundException exception) {
		return ResponseEntity.status(HttpStatus.NOT_FOUND)
			.body(Map.of("error", exception.getMessage()));
	}
}
