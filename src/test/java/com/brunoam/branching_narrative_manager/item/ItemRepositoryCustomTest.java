package com.brunoam.branching_narrative_manager.item;

import com.brunoam.branching_narrative_manager.item.dto.MinimalItemDTO;
import com.brunoam.branching_narrative_manager.shared.dto.PageableResultDTO;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@DataJpaTest
public class ItemRepositoryCustomTest {

    @Autowired
    private ItemRepositoryCustom itemRepository;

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
        goldKeyItem.setSuffix("");
        goldKeyItem.setDecimalPlaces(0);
        goldKeyItem.setTagGroup("Key");
        goldKeyItem.setStory(story);
        entityManager.persistAndFlush(goldKeyItem);

        Item rubySwordItem = new Item();
        rubySwordItem.setName("Ruby Sword");
        rubySwordItem.setDescription("A beautiful sword with a ruby in the hilt");
        rubySwordItem.setSuffix("");
        rubySwordItem.setDecimalPlaces(0);
        rubySwordItem.setTagGroup("Weapon");
        rubySwordItem.setStory(story);
        entityManager.persistAndFlush(rubySwordItem);

        return Map.of("storyID", story.getId(),
                "goldKeyItemID", goldKeyItem.getId(),
                "rubySwordItemID", rubySwordItem.getId());
    }

    @Nested
    class SearchItemsByStoryIdTests {
        @Test
        @DisplayName("Should return items matching the search term for a given story ID")
        void shouldReturnItemsMatchingSearchTermForGivenStoryID() {
            UUID storyId = buildDataBase().get("storyID");

            when(repositoryUtils.formarLike("key")).thenReturn("%key%");
            when(repositoryUtils.getOffset(1, 10)).thenReturn(0);

            PageableResultDTO<List<MinimalItemDTO>> result = itemRepository.searchItemsByStoryId(storyId, "key", 1, 10);

            assertEquals(1, result.elementCount());
            assertEquals(1, result.data().size());
            assertEquals("Gold Key", result.data().get(0).name());
        }

        @Test
        @DisplayName("Should return all items for a given story ID when search term is empty")
        void shouldReturnAllItemsForGivenStoryIDWhenSearchTermIsEmpty() {
            UUID storyId = buildDataBase().get("storyID");

            PageableResultDTO<List<MinimalItemDTO>> result = itemRepository.searchItemsByStoryId(storyId, "", 1, 10);

            assertEquals(2, result.elementCount());
            assertEquals(2, result.data().size());
        }

        @Test
        @DisplayName("Should return an empty result when searching for a non-existent story ID")
        void shouldReturnEmptyResultWhenSearchingForNonExistentStoryID() {
            UUID nonExistentStoryId = UUID.randomUUID();

            PageableResultDTO<List<MinimalItemDTO>> result = itemRepository.searchItemsByStoryId(nonExistentStoryId, "key", 1, 10);

            assertEquals(0, result.elementCount());
            assertEquals(0, result.data().size());
        }
    }
}
