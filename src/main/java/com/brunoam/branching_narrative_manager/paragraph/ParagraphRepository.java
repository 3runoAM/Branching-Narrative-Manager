package com.brunoam.branching_narrative_manager.paragraph;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ParagraphRepository extends JpaRepository<Paragraph, UUID>, ParagraphRepositoryCustom {
    boolean existsByParagraphNumber(Integer paragraphNumber);
}
