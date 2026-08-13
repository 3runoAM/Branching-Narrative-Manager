package com.brunoam.branching_narrative_manager.story;

import com.brunoam.branching_narrative_manager.shared.dto.SearchDTO;
import com.brunoam.branching_narrative_manager.story.dto.CreateStoryDTO;
import com.brunoam.branching_narrative_manager.story.dto.UpdateStoryDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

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

        verify(storyService, times(1)).search(search.searchTerm(), search.pageNumber(), search.limit());
    }

    @Test
    @DisplayName("Should call StoryService when getting a minimal story by ID")
    void shouldCallStoryServiceWhenGettingMinimalStoryById() {
        UUID storyId = UUID.randomUUID();

        var result = storyFacade.getMinimalStory(storyId);

        verify(storyService, times(1)).getMinimalStory(storyId);
    }

    @Test
    @DisplayName("Should call StoryService when updating a story")
    void shouldCallStoryServiceWhenUpdatingStory() {
        UUID storyId = UUID.randomUUID();
        UpdateStoryDTO storyUpdate = new UpdateStoryDTO(storyId, "Updated Title", "Updated Plot Summary");

        storyFacade.updateStory(storyUpdate);

        verify(storyService, times(1)).updateStory(storyUpdate);
    }

    @Test
    @DisplayName("Should call StoryService when deleting a story by ID")
    void shouldCallStoryServiceWhenDeletingStoryById() {
        UUID storyId = UUID.randomUUID();

        storyFacade.deleteStory(storyId);

        verify(storyService, times(1)).deleteStory(storyId);
    }
}
