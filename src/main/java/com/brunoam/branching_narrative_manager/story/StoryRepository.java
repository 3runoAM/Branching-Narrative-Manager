package com.brunoam.branching_narrative_manager.story;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

interface StoryRepository extends JpaRepository<Story, UUID>, StoryRepositoryCustom {
    Optional<Story> findByTitleAndUsersId(String title, UUID userId);

    Optional<Story> getByIdAndTitleAndUsersId(UUID id, String title, UUID userId);

    Optional<Story> getByIdAndUsersId(UUID storyId, UUID userId);

    @Query("SELECT COUNT(DISTINCT c.destinationNumber) FROM Paragraph p JOIN p.choices c WHERE p.story.id = :storyId AND c.destinationNumber NOT IN (SELECT p2.paragraphNumber FROM Paragraph p2 WHERE p2.story.id = :storyId) AND p.story.users.id = :userId")
    Long countOrphanChoicesByStoryIdAndUsersId(UUID storyId, UUID userId);

    @Query("SELECT COUNT(p) FROM Paragraph p WHERE p.story.id = :storyId AND p.users.id = :userId")
    Long countParagraphsFromStoryByIdAndUsersId(UUID storyId, UUID userId);

    @Query("SELECT COUNT(i) FROM Item i WHERE i.story.id = :storyId AND i.users.id = :userId")
    Long countItemsByStoryIdAndUsersId(UUID storyId, UUID userId);

    @Query("SELECT COUNT(a) FROM Attribute a WHERE a.story.id = :storyId AND a.user.id = :userId")
    Long countAttributesByStoryIdAndUsersId(UUID storyId, UUID userId);

    @Query("SELECT COUNT(e) FROM Enemy e WHERE e.story.id = :storyId AND e.users.id = :userId")
    Long countEnemiesByStoryIdAndUsersId(UUID storyId, UUID userId);
}
