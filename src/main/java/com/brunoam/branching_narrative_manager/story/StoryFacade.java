package com.brunoam.branching_narrative_manager.story;

import com.brunoam.branching_narrative_manager.shared.dto.SearchDTO;
import com.brunoam.branching_narrative_manager.shared.dto.PageableResultDTO;
import com.brunoam.branching_narrative_manager.story.dto.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.PathVariable;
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

    public PageableResultDTO<List<MinimalStoryDTO>> searchStories(SearchDTO searchDTO) {
        return storyService.search(searchDTO.searchTerm(), searchDTO.pageNumber(), searchDTO.limit());
    }

    public StoryDashboardDTO getStory(UUID storyId) {
        return storyService.getStory(storyId);
    }

    public MinimalStoryDTO getMinimalStory(UUID storyId) {
        return storyService.getMinimalStory(storyId);
    }

    public void updateStory(UpdateStoryDTO updateStoryDTO) {
        storyService.updateStory(updateStoryDTO);
    }

    public void deleteStory(UUID storyId) {
        storyService.deleteStory(storyId);
    }

    public byte[] export(UUID id, String format) throws Exception {
        return storyService.export(id, format);
    }
}
