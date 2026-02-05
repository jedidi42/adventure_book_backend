package com.example.adventure.dto;

// DTO for book validation responses.

import java.util.List;

public record BookValidationResult(
	String bookId,
	String title,
	boolean valid,
	List<String> errors
) {
}
