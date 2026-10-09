package com.brunoam.branching_narrative_manager.paragraph;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface ParagraphRepository extends JpaRepository<Paragraph, UUID>, ParagraphRepositoryCustom {
    Optional<Paragraph> findByParagraphNumberAndStoryIdAndUsersId(Integer paragraphNumber, UUID storyId, UUID userId);

    Optional<Paragraph> findByIdAndUsersId(UUID paragraphId, UUID userId);

    @Query("SELECT COUNT(s) > 0 FROM Story s WHERE s.id = :storyId AND s.users.id = :userId")
    boolean existsStoryByIdAndUserId(UUID storyId, UUID userId);
}
