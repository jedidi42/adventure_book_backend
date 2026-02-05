package com.example.adventure.controller;

// REST controller for book APIs.

import com.example.adventure.domain.Book;
import com.example.adventure.dto.BookValidationResult;
import com.example.adventure.persistence.BookEntityRepository;
import com.example.adventure.persistence.BookMapper;
import com.example.adventure.service.BookUploadService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/books")
public class BookController {
	private final BookEntityRepository bookEntityRepository;
	private final BookUploadService bookUploadService;

	public BookController(BookEntityRepository bookEntityRepository, BookUploadService bookUploadService) {
		this.bookEntityRepository = bookEntityRepository;
		this.bookUploadService = bookUploadService;
	}

	@GetMapping
	public List<Book> listBooks() {
		return bookEntityRepository.findAll().stream()
			.map(BookMapper::toDomain)
			.toList();
	}

	@GetMapping("/{bookId}")
	public ResponseEntity<Book> getBook(@PathVariable String bookId) {
		return bookEntityRepository.findById(bookId)
			.map(BookMapper::toDomain)
			.map(ResponseEntity::ok)
			.orElseGet(() -> ResponseEntity.notFound().build());
	}

	@PostMapping("/validate-json")
	public ResponseEntity<BookValidationResult> validateBookJson(@RequestBody String json) {
		BookValidationResult result = bookUploadService.validateJson(json, null);
		return ResponseEntity.ok(result);
	}

	@PostMapping("/json")
	public ResponseEntity<BookValidationResult> uploadBookJson(@RequestBody String json) {
		BookValidationResult result = bookUploadService.saveJson(json, null);
		if (!result.valid()) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(result);
		}
		return ResponseEntity.status(HttpStatus.CREATED).body(result);
	}
}
