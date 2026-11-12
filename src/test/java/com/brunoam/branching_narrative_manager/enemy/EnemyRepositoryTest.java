package com.brunoam.branching_narrative_manager.enemy;

import com.brunoam.branching_narrative_manager.enemy.dto.MinimalEnemyDTO;
import com.brunoam.branching_narrative_manager.enemy.dto.MinimalEnemySelectDTO;
import com.brunoam.branching_narrative_manager.shared.dto.PageableResultDTO;
import com.brunoam.branching_narrative_manager.shared.util.RepositoryUtils;
import com.brunoam.branching_narrative_manager.story.Story;
import com.brunoam.branching_narrative_manager.user.Users;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@DataJpaTest
class EnemyRepositoryTest {

    @Autowired
    private EnemyRepository enemyRepository;

    @Autowired
    private TestEntityManager entityManager;

    @MockitoBean
    private RepositoryUtils repositoryUtils;

    private Map<String, UUID> buildDatabase() {
        Users user = createUser("user@email.com");
        Users otherUser = createUser("other@email.com");

        Story story = createStory("Test Story", user);
        Story otherStory = createStory("Other Story", otherUser);

        Enemy goblin = createEnemy(
                "Goblin",
                "A dangerous goblin",
                "goblin",
                story,
                user
        );

        Enemy dragon = createEnemy(
                "Dragon",
                "A powerful dragon",
                "dragon",
                story,
                user
        );

        Enemy otherEnemy = createEnemy(
                "Other Enemy",
                "Enemy from another user",
                "other",
                otherStory,
                otherUser
        );

        return Map.of(
                "userId", user.getId(),
                "otherUserId", otherUser.getId(),
                "storyId", story.getId(),
                "otherStoryId", otherStory.getId(),
                "goblinId", goblin.getId(),
                "dragonId", dragon.getId(),
                "otherEnemyId", otherEnemy.getId()
        );
    }

    private Users createUser(String email) {
        Users user = new Users();
        user.setEmail(email);
        user.setPassword("password123456");

        entityManager.persistAndFlush(user);
        return user;
    }

    private Story createStory(String title, Users user) {
        Story story = new Story();
        story.setTitle(title);
        story.setPlot("Story plot");
        story.setUsers(user);

        entityManager.persistAndFlush(story);
        return story;
    }

    private Enemy createEnemy(
            String name,
            String description,
            String tagGroup,
            Story story,
            Users user
    ) {
        Enemy enemy = new Enemy();
        enemy.setName(name);
        enemy.setDescription(description);
        enemy.setTagGroup(tagGroup);
        enemy.setAttributes(List.of());
        enemy.setStory(story);
        enemy.setUsers(user);

        entityManager.persistAndFlush(enemy);
        return enemy;
    }

    @Nested
    class ExistsByStoryIdAndUserId {

        @Test
        @DisplayName("Should return true when the story has enemies for the user")
        void shouldReturnTrueWhenStoryHasEnemiesForUser() {
            Map<String, UUID> ids = buildDatabase();

            boolean exists = enemyRepository.existsByStoryIdAndUserId(
                    ids.get("storyId"),
                    ids.get("userId")
            );

            assertTrue(exists);
        }

        @Test
        @DisplayName("Should return false when the enemies belong to another user")
        void shouldReturnFalseWhenEnemiesBelongToAnotherUser() {
            Map<String, UUID> ids = buildDatabase();

            boolean exists = enemyRepository.existsByStoryIdAndUserId(
                    ids.get("storyId"),
                    ids.get("otherUserId")
            );

            assertFalse(exists);
        }

        @Test
        @DisplayName("Should return false for a nonexistent story")
        void shouldReturnFalseForNonexistentStory() {
            Map<String, UUID> ids = buildDatabase();

            boolean exists = enemyRepository.existsByStoryIdAndUserId(
                    UUID.randomUUID(),
                    ids.get("userId")
            );

            assertFalse(exists);
        }
    }

    @Nested
    class FindByIdAndUsersId {

        @Test
        @DisplayName("Should return the enemy when it belongs to the user")
        void shouldReturnEnemyWhenItBelongsToUser() {
            Map<String, UUID> ids = buildDatabase();

            Optional<Enemy> result = enemyRepository.findByIdAndUsersId(
                    ids.get("goblinId"),
                    ids.get("userId")
            );

            assertTrue(result.isPresent());
            assertEquals("Goblin", result.get().getName());
            assertEquals("A dangerous goblin", result.get().getDescription());
            assertEquals("goblin", result.get().getTagGroup());
        }

        @Test
        @DisplayName("Should return empty when the enemy belongs to another user")
        void shouldReturnEmptyWhenEnemyBelongsToAnotherUser() {
            Map<String, UUID> ids = buildDatabase();

            Optional<Enemy> result = enemyRepository.findByIdAndUsersId(
                    ids.get("goblinId"),
                    ids.get("otherUserId")
            );

            assertTrue(result.isEmpty());
        }

        @Test
        @DisplayName("Should return empty for a nonexistent enemy")
        void shouldReturnEmptyForNonexistentEnemy() {
            Map<String, UUID> ids = buildDatabase();

            Optional<Enemy> result = enemyRepository.findByIdAndUsersId(
                    UUID.randomUUID(),
                    ids.get("userId")
            );

            assertTrue(result.isEmpty());
        }
    }

    @Nested
    class FindByIdAndUsersIdAndStoryId {

        @Test
        @DisplayName("Should return the enemy when it belongs to the user and story")
        void shouldReturnEnemyWhenItBelongsToUserAndStory() {
            Map<String, UUID> ids = buildDatabase();

            Optional<Enemy> result =
                    enemyRepository.findByIdAndUsersIdAndStoryId(
                            ids.get("goblinId"),
                            ids.get("userId"),
                            ids.get("storyId")
                    );

            assertTrue(result.isPresent());
            assertEquals("Goblin", result.get().getName());
        }

        @Test
        @DisplayName("Should return empty when the enemy belongs to another story")
        void shouldReturnEmptyWhenEnemyBelongsToAnotherStory() {
            Map<String, UUID> ids = buildDatabase();

            Optional<Enemy> result =
                    enemyRepository.findByIdAndUsersIdAndStoryId(
                            ids.get("goblinId"),
                            ids.get("userId"),
                            ids.get("otherStoryId")
                    );

            assertTrue(result.isEmpty());
        }
    }

    @Nested
    class FindAllMinimalEnemiesByStoryIdAndUsersId {

        @Test
        @DisplayName("Should return all minimal enemies from the story")
        void shouldReturnAllMinimalEnemiesFromStory() {
            Map<String, UUID> ids = buildDatabase();

            List<MinimalEnemySelectDTO> result =
                    enemyRepository.findAllMinimalEnemiesByStoryIdAndUsersId(
                            ids.get("storyId"),
                            ids.get("userId")
                    );

            assertEquals(2, result.size());

            assertTrue(result.stream().anyMatch(enemy ->
                    enemy.id().equals(ids.get("goblinId"))
                            && enemy.name().equals("Goblin")
            ));

            assertTrue(result.stream().anyMatch(enemy ->
                    enemy.id().equals(ids.get("dragonId"))
                            && enemy.name().equals("Dragon")
            ));
        }

        @Test
        @DisplayName("Should return an empty list for another user")
        void shouldReturnEmptyListForAnotherUser() {
            Map<String, UUID> ids = buildDatabase();

            List<MinimalEnemySelectDTO> result =
                    enemyRepository.findAllMinimalEnemiesByStoryIdAndUsersId(
                            ids.get("storyId"),
                            ids.get("otherUserId")
                    );

            assertTrue(result.isEmpty());
        }
    }

    @Nested
    class FindEnemiesByStoryIdAndUserId {

        @Test
        @DisplayName("Should return enemies matching the search term")
        void shouldReturnEnemiesMatchingSearchTerm() {
            Map<String, UUID> ids = buildDatabase();

            when(repositoryUtils.getOffset(1, 10)).thenReturn(0);

            PageableResultDTO<List<MinimalEnemyDTO>> result =
                    enemyRepository.findEnemiesByStoryIdAndUserId(
                            ids.get("storyId"),
                            "gob",
                            1,
                            10,
                            ids.get("userId")
                    );

            assertEquals(1L, result.elementCount());
            assertEquals(1, result.data().size());
            assertEquals("Goblin", result.data().get(0).name());
            assertEquals("A dangerous goblin", result.data().get(0).description());
            assertEquals("goblin", result.data().get(0).tagGroup());
        }

        @Test
        @DisplayName("Should return all enemies when the search term is empty")
        void shouldReturnAllEnemiesWhenSearchTermIsEmpty() {
            Map<String, UUID> ids = buildDatabase();

            when(repositoryUtils.getOffset(1, 10)).thenReturn(0);

            PageableResultDTO<List<MinimalEnemyDTO>> result =
                    enemyRepository.findEnemiesByStoryIdAndUserId(
                            ids.get("storyId"),
                            "",
                            1,
                            10,
                            ids.get("userId")
                    );

            assertEquals(2L, result.elementCount());
            assertEquals(2, result.data().size());
        }

        @Test
        @DisplayName("Should return an empty result for a nonexistent story")
        void shouldReturnEmptyResultForNonexistentStory() {
            Map<String, UUID> ids = buildDatabase();

            when(repositoryUtils.getOffset(1, 10)).thenReturn(0);

            PageableResultDTO<List<MinimalEnemyDTO>> result =
                    enemyRepository.findEnemiesByStoryIdAndUserId(
                            UUID.randomUUID(),
                            "",
                            1,
                            10,
                            ids.get("userId")
                    );

            assertEquals(0L, result.elementCount());
            assertTrue(result.data().isEmpty());
        }
    }
}