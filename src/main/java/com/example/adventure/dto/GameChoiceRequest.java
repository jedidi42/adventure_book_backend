package com.example.adventure.dto;

// DTO for making a game choice.

public record GameChoiceRequest(Integer optionIndex, String gotoId) {
}
