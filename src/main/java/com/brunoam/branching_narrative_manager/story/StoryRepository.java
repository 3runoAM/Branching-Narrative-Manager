package com.brunoam.branching_narrative_manager.story;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

interface StoryRepository extends JpaRepository<Story, UUID>, StoryRepositoryCustom {
    Optional<Story> getByIdAndTitle(UUID id, String title);

    @Query("SELECT COUNT(DISTINCT c.destinationNumber) FROM Paragraph p JOIN p.choices c WHERE p.story.id = :storyId AND c.destinationNumber NOT IN (SELECT p2.paragraphNumber FROM Paragraph p2 WHERE p2.story.id = :storyId)")
    Long countOrphanChoicesByStoryId(UUID storyId);

    @Query("SELECT COUNT(p) FROM Paragraph p WHERE p.story.id = :storyId")
    Long countParagraphsFromStoryById(UUID storyId);

    Optional<Story> findByTitle(String title);
}
