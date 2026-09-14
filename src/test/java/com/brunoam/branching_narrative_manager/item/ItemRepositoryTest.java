package com.brunoam.branching_narrative_manager.item;

import com.brunoam.branching_narrative_manager.shared.util.RepositoryUtils;
import com.brunoam.branching_narrative_manager.story.Story;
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
        Story story = new Story();
        story.setTitle("Story");
        story.setPlot("Story Plot");
        entityManager.persistAndFlush(story);

        Item goldKeyItem = new Item();
        goldKeyItem.setName("Gold Key");
        goldKeyItem.setDescription("A really shiny gold key");
        goldKeyItem.setPrefix("");
        goldKeyItem.setDecimalPlaces(0);
        goldKeyItem.setTagGroup("Key");
        goldKeyItem.setStory(story);
        entityManager.persistAndFlush(goldKeyItem);

        Item rubySwordItem = new Item();
        rubySwordItem.setName("Ruby Sword");
        rubySwordItem.setDescription("A beautiful sword with a ruby in the hilt");
        rubySwordItem.setPrefix("");
        rubySwordItem.setDecimalPlaces(0);
        rubySwordItem.setTagGroup("Weapon");
        rubySwordItem.setStory(story);
        entityManager.persistAndFlush(rubySwordItem);

        return Map.of("storyID", story.getId(),
                "goldKeyItemID", goldKeyItem.getId(),
                "rubySwordItemID", rubySwordItem.getId());
    }

    @Nested
    class countItemsByStoryId {
        @Test
        @DisplayName("Should return the correct count of items for a given story ID")
        void shouldReturnTheCorrectCountOfItemsForAGivenStoryID() {
            UUID storyID = buildDataBase().get("storyID");

            Integer count = ItemRepository.countItemsByStoryId(storyID);

            assertEquals(2, count);
        }
    }

    @Nested
    class findItemById {
        @Test
        @DisplayName("Should return the correct item for a given item ID")
        void shouldReturnTheCorrectItemForAGivenItemID() {
            UUID keyItemID = buildDataBase().get("goldKeyItemID");

            Item itemDTO = ItemRepository.findItemById(keyItemID);

            assertEquals("Gold Key", itemDTO.getName());
            assertEquals("A really shiny gold key", itemDTO.getDescription());
            assertEquals("", itemDTO.getPrefix());
            assertEquals(0, itemDTO.getDecimalPlaces());
            assertEquals("Key", itemDTO.getTagGroup());
        }
    }
}
