package com.example.adventure.persistence.entity;

// JPA entity for options.

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "options")
public class OptionEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private String description;
	private String gotoId;

	@ManyToOne
	@JoinColumn(name = "section_id")
	private SectionEntity section;

	@OneToOne(mappedBy = "option", cascade = CascadeType.ALL, orphanRemoval = true)
	private ConsequenceEntity consequence;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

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

	public SectionEntity getSection() {
		return section;
	}

	public void setSection(SectionEntity section) {
		this.section = section;
	}

	public ConsequenceEntity getConsequence() {
		return consequence;
	}

	public void setConsequence(ConsequenceEntity consequence) {
		this.consequence = consequence;
	}
}
