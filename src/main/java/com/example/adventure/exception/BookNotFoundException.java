package com.example.adventure.exception;

// Exception for missing books.

public class BookNotFoundException extends RuntimeException {
	public BookNotFoundException(String bookId) {
		super("Book not found: " + bookId);
	}
}
