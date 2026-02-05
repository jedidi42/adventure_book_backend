package com.example.adventure.persistence;

// Maps between domain models and JPA entities.

import com.example.adventure.domain.Book;
import com.example.adventure.domain.Consequence;
import com.example.adventure.domain.Option;
import com.example.adventure.domain.Section;
import com.example.adventure.persistence.entity.BookEntity;
import com.example.adventure.persistence.entity.ConsequenceEntity;
import com.example.adventure.persistence.entity.OptionEntity;
import com.example.adventure.persistence.entity.SectionEntity;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class BookMapper {
	private BookMapper() {
	}

	public static BookEntity toEntity(Book book) {
		BookEntity entity = new BookEntity();
		entity.setId(book.getId());
		entity.setTitle(book.getTitle());
		entity.setAuthor(book.getAuthor());
		entity.setDifficulty(book.getDifficulty());
		entity.setType(book.getType());
		entity.setValid(book.isValid());

		Set<SectionEntity> sectionEntities = new LinkedHashSet<>();
		if (book.getSections() != null) {
			for (Section section : book.getSections()) {
				SectionEntity sectionEntity = new SectionEntity();
				sectionEntity.setSectionId(section.getId());
				sectionEntity.setText(section.getText());
				sectionEntity.setType(section.getType());
				sectionEntity.setBook(entity);

				Set<OptionEntity> optionEntities = new LinkedHashSet<>();
				if (section.getOptions() != null) {
					for (Option option : section.getOptions()) {
						OptionEntity optionEntity = new OptionEntity();
						optionEntity.setDescription(option.getDescription());
						optionEntity.setGotoId(option.getGotoId());
						optionEntity.setSection(sectionEntity);

						if (option.getConsequence() != null) {
							ConsequenceEntity consequenceEntity = new ConsequenceEntity();
							consequenceEntity.setType(option.getConsequence().getType());
							consequenceEntity.setValue(option.getConsequence().getValue());
							consequenceEntity.setText(option.getConsequence().getText());
							consequenceEntity.setOption(optionEntity);
							optionEntity.setConsequence(consequenceEntity);
						}

						optionEntities.add(optionEntity);
					}
				}

				sectionEntity.setOptions(optionEntities);
				sectionEntities.add(sectionEntity);
			}
		}

		entity.setSections(sectionEntities);
		return entity;
	}

	public static Book toDomain(BookEntity entity) {
		Book book = new Book();
		book.setId(entity.getId());
		book.setTitle(entity.getTitle());
		book.setAuthor(entity.getAuthor());
		book.setDifficulty(entity.getDifficulty());
		book.setType(entity.getType());
		book.setValid(Boolean.TRUE.equals(entity.isValid()));

		List<Section> sections = new ArrayList<>();
		if (entity.getSections() != null) {
			for (SectionEntity sectionEntity : entity.getSections()) {
				Section section = new Section();
				section.setId(sectionEntity.getSectionId());
				section.setText(sectionEntity.getText());
				section.setType(sectionEntity.getType());

				List<Option> options = new ArrayList<>();
				if (sectionEntity.getOptions() != null) {
					for (OptionEntity optionEntity : sectionEntity.getOptions()) {
						Option option = new Option();
						option.setDescription(optionEntity.getDescription());
						option.setGotoId(optionEntity.getGotoId());

						if (optionEntity.getConsequence() != null) {
							Consequence consequence = new Consequence();
							consequence.setType(optionEntity.getConsequence().getType());
							consequence.setValue(optionEntity.getConsequence().getValue());
							consequence.setText(optionEntity.getConsequence().getText());
							option.setConsequence(consequence);
						}

						options.add(option);
					}
				}

				section.setOptions(options);
				sections.add(section);
			}
		}

		book.setSections(sections);
		return book;
	}
}
