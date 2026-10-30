package com.brunoam.branching_narrative_manager.attribute;

import com.brunoam.branching_narrative_manager.attribute.dto.MinimalAttributeSelectDTO;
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

@DataJpaTest
class AttributeRepositoryTest {

    @Autowired
    private AttributeRepository attributeRepository;

    @Autowired
    private TestEntityManager entityManager;

    @MockitoBean
    private RepositoryUtils repositoryUtils;

    private Map<String, UUID> buildDatabase() {
        Users user = new Users();
        user.setEmail("user@email.com");
        user.setPassword("password123456");
        entityManager.persistAndFlush(user);

        Users otherUser = new Users();
        otherUser.setEmail("other@email.com");
        otherUser.setPassword("password123456");
        entityManager.persistAndFlush(otherUser);

        Story story = new Story();
        story.setTitle("Test Story");
        story.setPlot("Test story plot");
        story.setUsers(user);
        entityManager.persistAndFlush(story);

        Story otherStory = new Story();
        otherStory.setTitle("Other Story");
        otherStory.setPlot("Other story plot");
        otherStory.setUsers(otherUser);
        entityManager.persistAndFlush(otherStory);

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

        Attribute otherAttribute = createAttribute(
                "Other Attribute",
                "Attribute from another user",
                50L,
                "OTH",
                otherStory,
                otherUser
        );

        return Map.of(
                "userId", user.getId(),
                "otherUserId", otherUser.getId(),
                "storyId", story.getId(),
                "otherStoryId", otherStory.getId(),
                "strengthId", strength.getId(),
                "healthId", health.getId(),
                "otherAttributeId", otherAttribute.getId()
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
    class ExistsByStoryIdAndUserId {

        @Test
        @DisplayName("Should return true when the story has attributes for the user")
        void shouldReturnTrueWhenStoryHasAttributesForUser() {
            Map<String, UUID> ids = buildDatabase();

            boolean exists = attributeRepository.existsByStoryIdAndUserId(
                    ids.get("storyId"),
                    ids.get("userId")
            );

            assertTrue(exists);
        }

        @Test
        @DisplayName("Should return false when the story has no attributes for the user")
        void shouldReturnFalseWhenStoryHasNoAttributesForUser() {
            Map<String, UUID> ids = buildDatabase();

            boolean exists = attributeRepository.existsByStoryIdAndUserId(
                    ids.get("storyId"),
                    ids.get("otherUserId")
            );

            assertFalse(exists);
        }

        @Test
        @DisplayName("Should return false for a nonexistent story")
        void shouldReturnFalseForNonexistentStory() {
            Map<String, UUID> ids = buildDatabase();

            boolean exists = attributeRepository.existsByStoryIdAndUserId(
                    UUID.randomUUID(),
                    ids.get("userId")
            );

            assertFalse(exists);
        }
    }

    @Nested
    class FindByIdAndUserId {

        @Test
        @DisplayName("Should return the attribute when it belongs to the user")
        void shouldReturnAttributeWhenItBelongsToUser() {
            Map<String, UUID> ids = buildDatabase();

            Optional<Attribute> result =
                    attributeRepository.findByIdAndUserId(
                            ids.get("strengthId"),
                            ids.get("userId")
                    );

            assertTrue(result.isPresent());
            assertEquals("Strength", result.get().getName());
            assertEquals("Character strength", result.get().getDescription());
            assertEquals(100L, result.get().getMaxValue());
            assertEquals("STR", result.get().getPrefix());
        }

        @Test
        @DisplayName("Should return empty when the attribute belongs to another user")
        void shouldReturnEmptyWhenAttributeBelongsToAnotherUser() {
            Map<String, UUID> ids = buildDatabase();

            Optional<Attribute> result =
                    attributeRepository.findByIdAndUserId(
                            ids.get("strengthId"),
                            ids.get("otherUserId")
                    );

            assertTrue(result.isEmpty());
        }

        @Test
        @DisplayName("Should return empty for a nonexistent attribute")
        void shouldReturnEmptyForNonexistentAttribute() {
            Map<String, UUID> ids = buildDatabase();

            Optional<Attribute> result =
                    attributeRepository.findByIdAndUserId(
                            UUID.randomUUID(),
                            ids.get("userId")
                    );

            assertTrue(result.isEmpty());
        }
    }

    @Nested
    class FindAllMinimalAttributesByStoryIdAndUsersId {

        @Test
        @DisplayName("Should return all minimal attributes from the story for the user")
        void shouldReturnAllMinimalAttributesFromStoryForUser() {
            Map<String, UUID> ids = buildDatabase();

            List<MinimalAttributeSelectDTO> result =
                    attributeRepository.findAllMinimalAttributesByStoryIdAndUsersId(
                            ids.get("storyId"),
                            ids.get("userId")
                    );

            assertEquals(2, result.size());

            assertTrue(result.stream().anyMatch(attribute ->
                    attribute.id().equals(ids.get("strengthId"))
                            && attribute.name().equals("Strength")
            ));

            assertTrue(result.stream().anyMatch(attribute ->
                    attribute.id().equals(ids.get("healthId"))
                            && attribute.name().equals("Health")
            ));
        }

        @Test
        @DisplayName("Should return an empty list when the user does not own the story attributes")
        void shouldReturnEmptyListWhenUserDoesNotOwnStoryAttributes() {
            Map<String, UUID> ids = buildDatabase();

            List<MinimalAttributeSelectDTO> result =
                    attributeRepository.findAllMinimalAttributesByStoryIdAndUsersId(
                            ids.get("storyId"),
                            ids.get("otherUserId")
                    );

            assertTrue(result.isEmpty());
        }

        @Test
        @DisplayName("Should return an empty list for a nonexistent story")
        void shouldReturnEmptyListForNonexistentStory() {
            Map<String, UUID> ids = buildDatabase();

            List<MinimalAttributeSelectDTO> result =
                    attributeRepository.findAllMinimalAttributesByStoryIdAndUsersId(
                            UUID.randomUUID(),
                            ids.get("userId")
                    );

            assertTrue(result.isEmpty());
        }
    }
}