package com.example.adventure.service;

// Validates book structure and rules.

import com.example.adventure.domain.Book;
import com.example.adventure.domain.Option;
import com.example.adventure.domain.Section;
import com.example.adventure.domain.enums.SectionType;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class BookValidationService {

	public List<String> validate(Book book) {
		List<String> errors = new ArrayList<>();
		if (book == null) {
			errors.add("Book is null");
			return errors;
		}

		List<Section> sections = book.getSections();
		if (sections == null || sections.isEmpty()) {
			errors.add("Book has no sections");
			return errors;
		}

		Set<String> sectionIds = new HashSet<>();
		int beginCount = 0;
		int endCount = 0;

		for (Section section : sections) {
			if (section == null) {
				errors.add("Book contains a null section");
				continue;
			}

			String sectionId = section.getId();
			if (sectionId == null || sectionId.isBlank()) {
				errors.add("Section has blank id");
			} else if (!sectionIds.add(sectionId)) {
				errors.add("Duplicate section id: " + sectionId);
			}

			SectionType type = section.getType();
			if (type == SectionType.BEGIN) {
				beginCount++;
			}
			if (type == SectionType.END) {
				endCount++;
			}

			if (type != SectionType.END) {
				List<Option> options = section.getOptions();
				if (options == null || options.isEmpty()) {
					errors.add("Section " + safeId(sectionId) + " has no options");
				}
			}
		}

		if (beginCount != 1) {
			errors.add("Book has " + beginCount + " BEGIN sections");
		}
		if (endCount == 0) {
			errors.add("Book has no END sections");
		}

		for (Section section : sections) {
			if (section == null || section.getOptions() == null) {
				continue;
			}
			for (Option option : section.getOptions()) {
				if (option == null) {
					errors.add("Section " + safeId(section.getId()) + " has a null option");
					continue;
				}
				String gotoId = option.getGotoId();
				if (gotoId == null || gotoId.isBlank()) {
					errors.add("Section " + safeId(section.getId()) + " has option with blank gotoId");
				} else if (!sectionIds.contains(gotoId)) {
					errors.add("Option gotoId " + gotoId + " does not match any section");
				}
			}
		}

		return errors;
	}

	private String safeId(String sectionId) {
		return sectionId == null ? "<null>" : sectionId;
	}
}
