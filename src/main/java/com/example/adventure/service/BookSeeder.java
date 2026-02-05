package com.example.adventure.service;

// Seeds the database with bundled books at startup.

import com.example.adventure.domain.Book;
import com.example.adventure.persistence.BookEntityRepository;
import com.example.adventure.persistence.BookMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Component;

@Component
public class BookSeeder {
	private static final Logger logger = LoggerFactory.getLogger(BookSeeder.class);

	private final ObjectMapper objectMapper = new ObjectMapper();
	private final BookEntityRepository bookEntityRepository;
	private final BookValidationService bookValidationService;
	private final ResourcePatternResolver resourcePatternResolver;

	public BookSeeder(
		BookEntityRepository bookEntityRepository,
		BookValidationService bookValidationService,
		ResourcePatternResolver resourcePatternResolver
	) {
		this.bookEntityRepository = bookEntityRepository;
		this.bookValidationService = bookValidationService;
		this.resourcePatternResolver = resourcePatternResolver;
	}

	@PostConstruct
	public void seedBooks() {
		Map<String, Book> loadedBooks = loadBooks();
		for (Map.Entry<String, Book> entry : loadedBooks.entrySet()) {
			String bookId = entry.getKey();
			Book book = entry.getValue();
			List<String> errors = bookValidationService.validate(book);
			boolean valid = errors.isEmpty();
			book.setValid(valid);
			if (!valid) {
				logger.warn("Book {} is invalid: {}", bookId, String.join("; ", errors));
			}
			if (bookEntityRepository.existsById(bookId)) {
				bookEntityRepository.deleteById(bookId);
			}
			bookEntityRepository.save(BookMapper.toEntity(book));
		}
		logger.info("Loaded {} books into database", bookEntityRepository.count());
	}

	private Map<String, Book> loadBooks() {
		Map<String, Book> books = new LinkedHashMap<>();
		Resource[] resources;
		try {
			resources = resourcePatternResolver.getResources("classpath:books/*.json");
		} catch (IOException exception) {
			logger.warn("Failed to read books from classpath", exception);
			return books;
		}

		for (Resource resource : resources) {
			String filename = resource.getFilename();
			if (filename == null) {
				logger.warn("Skipping resource with no filename: {}", resource.getDescription());
				continue;
			}

			String bookId = filename.replaceFirst("\\.json$", "");
			try (InputStream inputStream = resource.getInputStream()) {
				Book book = objectMapper.readValue(inputStream, Book.class);
				book.setId(bookId);
				books.put(bookId, book);
			} catch (IOException exception) {
				logger.warn("Failed to load book {}", bookId, exception);
			}
		}

		return books;
	}
}
