package com.example.adventure.domain;

// Domain model for option consequences.

import com.example.adventure.domain.enums.ConsequenceType;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Consequence {
	private ConsequenceType type;
	private String value;
	private String text;

	public ConsequenceType getType() {
		return type;
	}

	public void setType(ConsequenceType type) {
		this.type = type;
	}

	public String getValue() {
		return value;
	}

	public void setValue(String value) {
		this.value = value;
	}

	public String getText() {
		return text;
	}

	public void setText(String text) {
		this.text = text;
	}
}
