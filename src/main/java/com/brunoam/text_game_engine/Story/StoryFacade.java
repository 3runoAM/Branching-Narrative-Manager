package com.brunoam.text_game_engine.story;

import com.brunoam.text_game_engine.compartilhado.dto.SearchDTO;
import com.brunoam.text_game_engine.compartilhado.dto.PageableResultDTO;
import com.brunoam.text_game_engine.story.dto.CreateStoryDTO;
import com.brunoam.text_game_engine.story.dto.MinimalStoryDTO;
import com.brunoam.text_game_engine.story.dto.StoryDashboardDTO;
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
