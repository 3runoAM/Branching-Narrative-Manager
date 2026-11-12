package com.brunoam.branching_narrative_manager.enemy;

import com.brunoam.branching_narrative_manager.enemy.dto.MinimalEnemyDTO;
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
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DataJpaTest
class EnemyRepositoryCustomImplTest {

    @Autowired
    private EnemyRepositoryCustom enemyRepository;

    @Autowired
    private TestEntityManager entityManager;

    @MockitoBean
    private RepositoryUtils repositoryUtils;

    private Map<String, UUID> buildDatabase() {
        Users user = createUser("user@email.com");
        Users otherUser = createUser("other@email.com");

        Story story = createStory("Test Story", user);
        Story secondStory = createStory("Second Story", user);
        Story otherStory = createStory("Other Story", otherUser);

        Enemy goblin = createEnemy(
                "Goblin",
                "A dangerous goblin",
                "goblin",
                story,
                user
        );

        Enemy goblinKing = createEnemy(
                "Goblin King",
                "The leader of the goblins",
                "goblin",
                story,
                user
        );

        Enemy dragon = createEnemy(
                "Dragon",
                "A powerful dragon",
                "dragon",
                secondStory,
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
                "secondStoryId", secondStory.getId(),
                "otherStoryId", otherStory.getId(),
                "goblinId", goblin.getId(),
                "goblinKingId", goblinKing.getId(),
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
    class FindEnemiesByStoryIdAndUserId {

        @Test
        @DisplayName("Should return enemies matching the search term")
        void shouldReturnEnemiesMatchingSearchTerm() {
            Map<String, UUID> ids = buildDatabase();

            when(repositoryUtils.getOffset(1, 10)).thenReturn(0);

            PageableResultDTO<List<MinimalEnemyDTO>> result =
                    enemyRepository.findEnemiesByStoryIdAndUserId(
                            ids.get("storyId"),
                            "gObLiN",
                            1,
                            10,
                            ids.get("userId")
                    );

            assertEquals(2L, result.elementCount());
            assertEquals(2, result.data().size());

            assertTrue(result.data().stream().anyMatch(enemy ->
                    enemy.name().equals("Goblin")
                            && enemy.description().equals("A dangerous goblin")
                            && enemy.tagGroup().equals("goblin")
            ));

            assertTrue(result.data().stream().anyMatch(enemy ->
                    enemy.name().equals("Goblin King")
                            && enemy.description().equals("The leader of the goblins")
                            && enemy.tagGroup().equals("goblin")
            ));

            verify(repositoryUtils).getOffset(1, 10);
        }

        @Test
        @DisplayName("Should return all enemies from the story when the search term is blank")
        void shouldReturnAllEnemiesWhenSearchTermIsBlank() {
            Map<String, UUID> ids = buildDatabase();

            when(repositoryUtils.getOffset(1, 10)).thenReturn(0);

            PageableResultDTO<List<MinimalEnemyDTO>> result =
                    enemyRepository.findEnemiesByStoryIdAndUserId(
                            ids.get("storyId"),
                            " ",
                            1,
                            10,
                            ids.get("userId")
                    );

            assertEquals(2L, result.elementCount());
            assertEquals(2, result.data().size());
        }

        @Test
        @DisplayName("Should return enemies from all stories when story ID is null")
        void shouldReturnEnemiesFromAllStoriesWhenStoryIdIsNull() {
            Map<String, UUID> ids = buildDatabase();

            when(repositoryUtils.getOffset(1, 10)).thenReturn(0);

            PageableResultDTO<List<MinimalEnemyDTO>> result =
                    enemyRepository.findEnemiesByStoryIdAndUserId(
                            null,
                            null,
                            1,
                            10,
                            ids.get("userId")
                    );

            assertEquals(3L, result.elementCount());
            assertEquals(3, result.data().size());

            assertTrue(result.data().stream().anyMatch(enemy ->
                    enemy.name().equals("Goblin")
            ));

            assertTrue(result.data().stream().anyMatch(enemy ->
                    enemy.name().equals("Dragon")
            ));
        }

        @Test
        @DisplayName("Should only return enemies belonging to the requested user")
        void shouldOnlyReturnEnemiesBelongingToRequestedUser() {
            Map<String, UUID> ids = buildDatabase();

            when(repositoryUtils.getOffset(1, 10)).thenReturn(0);

            PageableResultDTO<List<MinimalEnemyDTO>> result =
                    enemyRepository.findEnemiesByStoryIdAndUserId(
                            null,
                            null,
                            1,
                            10,
                            ids.get("userId")
                    );

            assertEquals(3L, result.elementCount());
            assertTrue(result.data().stream()
                    .noneMatch(enemy -> enemy.name().equals("Other Enemy")));
        }

        @Test
        @DisplayName("Should return an empty result for a nonexistent story")
        void shouldReturnEmptyResultForNonexistentStory() {
            Map<String, UUID> ids = buildDatabase();

            when(repositoryUtils.getOffset(1, 10)).thenReturn(0);

            PageableResultDTO<List<MinimalEnemyDTO>> result =
                    enemyRepository.findEnemiesByStoryIdAndUserId(
                            UUID.randomUUID(),
                            null,
                            1,
                            10,
                            ids.get("userId")
                    );

            assertEquals(0L, result.elementCount());
            assertTrue(result.data().isEmpty());
        }

        @Test
        @DisplayName("Should apply pagination to the result")
        void shouldApplyPaginationToTheResult() {
            Map<String, UUID> ids = buildDatabase();

            when(repositoryUtils.getOffset(2, 2)).thenReturn(2);

            PageableResultDTO<List<MinimalEnemyDTO>> result =
                    enemyRepository.findEnemiesByStoryIdAndUserId(
                            null,
                            null,
                            2,
                            2,
                            ids.get("userId")
                    );

            assertEquals(3L, result.elementCount());
            assertEquals(1, result.data().size());
            verify(repositoryUtils).getOffset(2, 2);
        }

        @Test
        @DisplayName("Should return all results when limit is null")
        void shouldReturnAllResultsWhenLimitIsNull() {
            Map<String, UUID> ids = buildDatabase();

            PageableResultDTO<List<MinimalEnemyDTO>> result =
                    enemyRepository.findEnemiesByStoryIdAndUserId(
                            ids.get("storyId"),
                            null,
                            null,
                            null,
                            ids.get("userId")
                    );

            assertEquals(2L, result.elementCount());
            assertEquals(2, result.data().size());
        }
    }
}