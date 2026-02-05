package com.example.adventure.exception;

// Exception for invalid game choices.

public class InvalidChoiceException extends RuntimeException {
	public InvalidChoiceException(String message) {
		super(message);
	}
}
