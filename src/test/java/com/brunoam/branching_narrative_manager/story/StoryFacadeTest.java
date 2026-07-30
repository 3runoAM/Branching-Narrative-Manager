package com.brunoam.branching_narrative_manager.story;

import com.brunoam.branching_narrative_manager.compartilhado.dto.SearchDTO;
import com.brunoam.branching_narrative_manager.story.dto.CreateStoryDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class StoryFacadeTest {

    @Mock
    private StoryService storyService;

    @InjectMocks
    private StoryFacade storyFacade;

    private CreateStoryDTO getCreateStoryDTO() {
        return new CreateStoryDTO("Valid Title", "Valid Plot Summary");
    }

    @Test
    @DisplayName("Should call StroyService when creating a new story")
    void shouldCallStoryServiceWhenCreatingNewStory() {
        CreateStoryDTO createStoryDTO = getCreateStoryDTO();

        storyFacade.createStory(createStoryDTO);

        verify(storyService, times(1)).createStory(createStoryDTO);
    }

    @Test
    @DisplayName("Should call StoryService when getting a story by ID")
    void shouldCallStoryServiceWhenGettingStoryById() {
        UUID storyId = UUID.randomUUID();

        var result = storyFacade.getStory(storyId);

        verify(storyService, times(1)).getStory(storyId);
    }

    @Test
    @DisplayName("Should call StoryService when searching for stories")
    void shouldCallStoryServiceWhenSearchingForStories() {
        SearchDTO search = new SearchDTO("searchTerm", 1, 10);

        storyFacade.searchStories(search);

        verify(storyService, times(1)).search(search.searchTerm(), search.pageNumber(), search.limite());
    }
}
