package com.brunoam.branching_narrative_manager.story;

import com.brunoam.branching_narrative_manager.compartilhado.dto.SearchDTO;
import com.brunoam.branching_narrative_manager.compartilhado.dto.PageableResultDTO;
import com.brunoam.branching_narrative_manager.story.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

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
        return storyService.search(searchDTO.searchTerm(), searchDTO.pageNumber(), searchDTO.limite());
    }
}
