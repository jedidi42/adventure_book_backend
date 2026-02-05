package com.example.adventure.domain;

// Domain model for a section option.

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Option {
	private String description;
	private String gotoId;
	private Consequence consequence;

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getGotoId() {
		return gotoId;
	}

	public void setGotoId(String gotoId) {
		this.gotoId = gotoId;
	}

	public Consequence getConsequence() {
		return consequence;
	}

	public void setConsequence(Consequence consequence) {
		this.consequence = consequence;
	}
}
