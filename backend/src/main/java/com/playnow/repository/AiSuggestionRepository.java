package com.playnow.repository;

import com.playnow.model.AiSuggestion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Data access for the ai_suggestions table.
 */
public interface AiSuggestionRepository extends JpaRepository<AiSuggestion, Integer> {

    List<AiSuggestion> findByUserId(Integer userId);
}
