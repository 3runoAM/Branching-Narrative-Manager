package com.brunoam.branching_narrative_manager.story;

import com.brunoam.branching_narrative_manager.shared.dto.SearchDTO;
import com.brunoam.branching_narrative_manager.shared.dto.PageableResultDTO;
import com.brunoam.branching_narrative_manager.story.dto.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class StoryFacade {

    private final StoryService storyService;

    public void createStory(CreateStoryDTO storyDTO) {
        storyService.createStory(storyDTO);
    }

    public StoryDashboardDTO getStory(UUID storyId) {
        return storyService.getStory(storyId);
    }

    public PageableResultDTO<List<MinimalStoryDTO>> searchStories(SearchDTO searchDTO) {
        return storyService.search(searchDTO.searchTerm(), searchDTO.pageNumber(), searchDTO.limit());
    }

    public void updateStory(UpdateStoryDTO updateStoryDTO) {
        storyService.updateStory(updateStoryDTO);
    }

    public MinimalStoryDTO getMinimalStory(UUID storyId) {
        return storyService.getMinimalStory(storyId);
    }
}
