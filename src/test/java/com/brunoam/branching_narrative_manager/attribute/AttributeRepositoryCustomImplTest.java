package com.brunoam.branching_narrative_manager.attribute;

import com.brunoam.branching_narrative_manager.attribute.dto.AttributeDTO;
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
import static org.mockito.Mockito.when;

@DataJpaTest
class AttributeRepositoryCustomImplTest {

    @Autowired
    private AttributeRepositoryCustom attributeRepository;

    @Autowired
    private TestEntityManager entityManager;

    @MockitoBean
    private RepositoryUtils repositoryUtils;

    private Map<String, UUID> buildDatabase() {
        Users user = new Users();
        user.setEmail("user@email.com");
        user.setPassword("password123456");
        entityManager.persistAndFlush(user);

        Story story = new Story();
        story.setTitle("Test Story");
        story.setPlot("Test story plot");
        story.setUsers(user);
        entityManager.persistAndFlush(story);

        Attribute strength = createAttribute(
                "Strength",
                "Character strength",
                100L,
                "STR",
                story,
                user
        );

        Attribute health = createAttribute(
                "Health",
                "Character health",
                100L,
                "HP",
                story,
                user
        );

        Attribute agility = createAttribute(
                "Agility",
                "Character agility",
                50L,
                "AGI",
                story,
                user
        );

        return Map.of(
                "userId", user.getId(),
                "storyId", story.getId(),
                "strengthId", strength.getId(),
                "healthId", health.getId(),
                "agilityId", agility.getId()
        );
    }

    private Attribute createAttribute(
            String name,
            String description,
            Long maxValue,
            String prefix,
            Story story,
            Users user
    ) {
        Attribute attribute = new Attribute();
        attribute.setName(name);
        attribute.setDescription(description);
        attribute.setMaxValue(maxValue);
        attribute.setPrefix(prefix);
        attribute.setStory(story);
        attribute.setUser(user);

        entityManager.persistAndFlush(attribute);

        return attribute;
    }

    @Nested
    class FindAttributesByStoryIdAndUserId {

        @Test
        @DisplayName("Should return attributes matching the name search term")
        void shouldReturnAttributesMatchingNameSearchTerm() {
            Map<String, UUID> ids = buildDatabase();

            when(repositoryUtils.formarLike("strength"))
                    .thenReturn("%strength%");
            when(repositoryUtils.getOffset(1, 10))
                    .thenReturn(0);

            PageableResultDTO<List<AttributeDTO>> result =
                    attributeRepository.findAttributesByStoryIdAndUserId(
                            ids.get("storyId"),
                            "Strength",
                            1,
                            10,
                            ids.get("userId")
                    );

            assertEquals(1, result.elementCount());
            assertEquals(1, result.data().size());
            assertEquals("Strength", result.data().get(0).name());
            assertEquals(100L, result.data().get(0).maxValue());
            assertEquals("STR", result.data().get(0).prefix());
            assertEquals(ids.get("storyId"), result.data().get(0).storyId());
        }

        @Test
        @DisplayName("Should return attributes matching the prefix search term")
        void shouldReturnAttributesMatchingPrefixSearchTerm() {
            Map<String, UUID> ids = buildDatabase();

            when(repositoryUtils.formarLike("hp"))
                    .thenReturn("%hp%");
            when(repositoryUtils.getOffset(1, 10))
                    .thenReturn(0);

            PageableResultDTO<List<AttributeDTO>> result =
                    attributeRepository.findAttributesByStoryIdAndUserId(
                            ids.get("storyId"),
                            "HP",
                            1,
                            10,
                            ids.get("userId")
                    );

            assertEquals(1, result.elementCount());
            assertEquals(1, result.data().size());
            assertEquals("Health", result.data().get(0).name());
            assertEquals("HP", result.data().get(0).prefix());
        }

        @Test
        @DisplayName("Should return all attributes when the search term is empty")
        void shouldReturnAllAttributesWhenSearchTermIsEmpty() {
            Map<String, UUID> ids = buildDatabase();

            when(repositoryUtils.getOffset(1, 10))
                    .thenReturn(0);

            PageableResultDTO<List<AttributeDTO>> result =
                    attributeRepository.findAttributesByStoryIdAndUserId(
                            ids.get("storyId"),
                            "",
                            1,
                            10,
                            ids.get("userId")
                    );

            assertEquals(3, result.elementCount());
            assertEquals(3, result.data().size());
        }

        @Test
        @DisplayName("Should return all attributes when the search term is blank")
        void shouldReturnAllAttributesWhenSearchTermIsBlank() {
            Map<String, UUID> ids = buildDatabase();

            when(repositoryUtils.getOffset(1, 10))
                    .thenReturn(0);

            PageableResultDTO<List<AttributeDTO>> result =
                    attributeRepository.findAttributesByStoryIdAndUserId(
                            ids.get("storyId"),
                            "   ",
                            1,
                            10,
                            ids.get("userId")
                    );

            assertEquals(3, result.elementCount());
            assertEquals(3, result.data().size());
        }

        @Test
        @DisplayName("Should apply pagination to the result")
        void shouldApplyPaginationToResult() {
            Map<String, UUID> ids = buildDatabase();

            when(repositoryUtils.getOffset(2, 1))
                    .thenReturn(1);

            PageableResultDTO<List<AttributeDTO>> result =
                    attributeRepository.findAttributesByStoryIdAndUserId(
                            ids.get("storyId"),
                            "",
                            2,
                            1,
                            ids.get("userId")
                    );

            assertEquals(3, result.elementCount());
            assertEquals(1, result.data().size());
            assertEquals(2, result.currentPage());
            assertEquals(1, result.pageSize());
            assertEquals(3, result.pageCount());
        }

        @Test
        @DisplayName("Should return all matching attributes when limit is null")
        void shouldReturnAllAttributesWhenLimitIsNull() {
            Map<String, UUID> ids = buildDatabase();

            PageableResultDTO<List<AttributeDTO>> result =
                    attributeRepository.findAttributesByStoryIdAndUserId(
                            ids.get("storyId"),
                            null,
                            null,
                            null,
                            ids.get("userId")
                    );

            assertEquals(3, result.elementCount());
            assertEquals(3, result.data().size());
            assertEquals(1, result.currentPage());
            assertEquals(3, result.pageSize());
            assertEquals(1, result.pageCount());
        }

        @Test
        @DisplayName("Should return an empty result for a nonexistent story")
        void shouldReturnEmptyResultForNonexistentStory() {
            Map<String, UUID> ids = buildDatabase();

            UUID nonexistentStoryId = UUID.randomUUID();

            PageableResultDTO<List<AttributeDTO>> result =
                    attributeRepository.findAttributesByStoryIdAndUserId(
                            nonexistentStoryId,
                            "",
                            1,
                            10,
                            ids.get("userId")
                    );

            assertEquals(0, result.elementCount());
            assertTrue(result.data().isEmpty());
        }

        @Test
        @DisplayName("Should return an empty result for a nonexistent user")
        void shouldReturnEmptyResultForNonexistentUser() {
            Map<String, UUID> ids = buildDatabase();

            PageableResultDTO<List<AttributeDTO>> result =
                    attributeRepository.findAttributesByStoryIdAndUserId(
                            ids.get("storyId"),
                            "",
                            1,
                            10,
                            UUID.randomUUID()
                    );

            assertEquals(0, result.elementCount());
            assertTrue(result.data().isEmpty());
        }

        @Test
        @DisplayName("Should search attributes without filtering by story when story ID is null")
        void shouldSearchAttributesWithoutStoryFilterWhenStoryIdIsNull() {
            Map<String, UUID> ids = buildDatabase();

            when(repositoryUtils.formarLike("health"))
                    .thenReturn("%health%");
            when(repositoryUtils.getOffset(1, 10))
                    .thenReturn(0);

            PageableResultDTO<List<AttributeDTO>> result =
                    attributeRepository.findAttributesByStoryIdAndUserId(
                            null,
                            "Health",
                            1,
                            10,
                            ids.get("userId")
                    );

            assertEquals(1, result.elementCount());
            assertEquals(1, result.data().size());
            assertEquals("Health", result.data().get(0).name());
        }
    }
}