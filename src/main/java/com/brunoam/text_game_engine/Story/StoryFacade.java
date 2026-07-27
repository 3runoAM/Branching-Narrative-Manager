package com.brunoam.text_game_engine.story;

import com.brunoam.text_game_engine.story.dto.CreateStoryDTO;
import com.brunoam.text_game_engine.story.dto.MinimalStoryDTO;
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
