package com.brunoam.branching_narrative_manager.paragraph;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ParagraphRepository extends JpaRepository<Paragraph, UUID>, ParagraphRepositoryCustom {
    Optional<Paragraph> findByParagraphNumberAndStoryId(Integer paragraphNumber, UUID storyId);
}
