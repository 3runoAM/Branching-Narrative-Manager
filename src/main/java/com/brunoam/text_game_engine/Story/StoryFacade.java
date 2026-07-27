package com.brunoam.text_game_engine.Story;

import com.brunoam.text_game_engine.Story.DTO.CreateStoryDTO;
import com.brunoam.text_game_engine.Story.DTO.MinimalStoryDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class StoryFacade {

    private final StoryService storyService;

    public void createStory(CreateStoryDTO storyDTO) {
        storyService.createStory(storyDTO);
    }

    public List<MinimalStoryDTO> getStories() {
        return storyService.getStories();
    }

}
