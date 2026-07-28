package com.brunoam.text_game_engine.paragraph;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ParagraphRepository extends JpaRepository<Paragraph, UUID> {
    boolean existsByParagraphNumber(Integer paragraphNumber);
}
