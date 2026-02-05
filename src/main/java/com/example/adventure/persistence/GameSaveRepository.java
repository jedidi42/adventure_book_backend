package com.example.adventure.persistence;

// Spring Data repository for saved games.

import com.example.adventure.persistence.entity.GameSaveEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GameSaveRepository extends JpaRepository<GameSaveEntity, String> {
	List<GameSaveEntity> findAllByOrderBySavedAtDesc();
}
