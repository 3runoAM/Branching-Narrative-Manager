package com.brunoam.branching_narrative_manager.item;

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

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
public class ItemRepositoryTest {

    @Autowired
    private ItemRepository ItemRepository;

    @Autowired
    private TestEntityManager entityManager;

    @MockitoBean
    private RepositoryUtils repositoryUtils;

    private Map<String, UUID> buildDataBase() {
        Users user = new Users();
        user.setEmail("user@email.com");
        user.setPassword("password123456");
        entityManager.persistAndFlush(user);

        Story story = new Story();
        story.setTitle("Story");
        story.setPlot("Story Plot");
        story.setUsers(user);
        entityManager.persistAndFlush(story);

        Item goldKeyItem = new Item();
        goldKeyItem.setName("Gold Key");
        goldKeyItem.setDescription("A really shiny gold key");
        goldKeyItem.setPrefix("");
        goldKeyItem.setDecimalPlaces(0);
        goldKeyItem.setTagGroup("Key");
        goldKeyItem.setStory(story);
        goldKeyItem.setUsers(user);
        entityManager.persistAndFlush(goldKeyItem);

        Item rubySwordItem = new Item();
        rubySwordItem.setName("Ruby Sword");
        rubySwordItem.setDescription("A beautiful sword with a ruby in the hilt");
        rubySwordItem.setPrefix("");
        rubySwordItem.setDecimalPlaces(0);
        rubySwordItem.setTagGroup("Weapon");
        rubySwordItem.setStory(story);
        rubySwordItem.setUsers(user);
        entityManager.persistAndFlush(rubySwordItem);

        return Map.of("userID", user.getId(),
                "storyID", story.getId(),
                "goldKeyItemID", goldKeyItem.getId(),
                "rubySwordItemID", rubySwordItem.getId());
    }

    @Nested
    class countItemsByStoryId {
        @Test
        @DisplayName("Should return the correct count of items for a given story ID")
        void shouldReturnTheCorrectCountOfItemsForAGivenStoryID() {
            Map<String, UUID> dataIds = buildDataBase();
            UUID storyId = dataIds.get("storyID");
            UUID userId = dataIds.get("userID");

            Integer count = ItemRepository.countItemsByStoryIdAndUsersId(storyId, userId);

            assertEquals(2, count);
        }
    }

    @Nested
    class findItemById {
        @Test
        @DisplayName("Should return the correct item for a given item ID")
        void shouldReturnTheCorrectItemForAGivenItemID() {
            Map<String, UUID> dataIds = buildDataBase();
            UUID keyItemID = dataIds.get("goldKeyItemID");
            UUID userId = dataIds.get("userID");

            Optional<Item> itemDTO = ItemRepository.findItemByIdAndUsersId(keyItemID, userId);

            assertTrue(itemDTO.isPresent());
            assertEquals("Gold Key", itemDTO.get().getName());
            assertEquals("A really shiny gold key", itemDTO.get().getDescription());
            assertEquals("", itemDTO.get().getPrefix());
            assertEquals(0, itemDTO.get().getDecimalPlaces());
            assertEquals("Key", itemDTO.get().getTagGroup());
        }
    }
}
