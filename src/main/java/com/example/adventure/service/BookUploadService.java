package com.example.adventure.service;

// Validates and saves uploaded book JSON.

import com.example.adventure.domain.Book;
import com.example.adventure.dto.BookValidationResult;
import com.example.adventure.persistence.BookEntityRepository;
import com.example.adventure.persistence.BookMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class BookUploadService {
	private static final Logger logger = LoggerFactory.getLogger(BookUploadService.class);

	private final ObjectMapper objectMapper = new ObjectMapper();
	private final BookValidationService bookValidationService;
	private final BookEntityRepository bookEntityRepository;

	public BookUploadService(
		BookValidationService bookValidationService,
		BookEntityRepository bookEntityRepository
	) {
		this.bookValidationService = bookValidationService;
		this.bookEntityRepository = bookEntityRepository;
	}

	public BookValidationResult validateJson(String json, String filename) {
		Book book = parseJson(json, filename);
		List<String> errors = bookValidationService.validate(book);
		boolean valid = errors.isEmpty();
		book.setValid(valid);
		return new BookValidationResult(book.getId(), book.getTitle(), valid, errors);
	}

	public BookValidationResult saveJson(String json, String filename) {
		Book book = parseJson(json, filename);
		List<String> errors = bookValidationService.validate(book);
		boolean valid = errors.isEmpty();
		book.setValid(valid);
		if (bookEntityRepository.existsById(book.getId())) {
			bookEntityRepository.deleteById(book.getId());
		}
		if (valid) {
			bookEntityRepository.save(BookMapper.toEntity(book));
		}
		return new BookValidationResult(book.getId(), book.getTitle(), valid, errors);
	}

	private Book parseJson(String json, String filename) {
		if (json == null || json.isBlank()) {
			throw new IllegalArgumentException("JSON is required");
		}
		String bookId = filename == null ? null : filename.replaceFirst("\\.json$", "");
		if (bookId == null || bookId.isBlank()) {
			bookId = "uploaded-" + UUID.randomUUID();
		}
		try {
			Book book = objectMapper.readValue(json, Book.class);
			book.setId(bookId);
			return book;
		} catch (IOException ex) {
			logger.warn("Failed to parse uploaded book {}", bookId, ex);
			throw new IllegalArgumentException("Invalid JSON input");
		}
	}
}
