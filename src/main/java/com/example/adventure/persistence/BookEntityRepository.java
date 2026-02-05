package com.example.adventure.persistence;

// Spring Data repository for books.

import com.example.adventure.persistence.entity.BookEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookEntityRepository extends JpaRepository<BookEntity, String> {
	@Override
	@EntityGraph(attributePaths = { "sections", "sections.options", "sections.options.consequence" })
	List<BookEntity> findAll();

	@Override
	@EntityGraph(attributePaths = { "sections", "sections.options", "sections.options.consequence" })
	Optional<BookEntity> findById(String bookId);
}
