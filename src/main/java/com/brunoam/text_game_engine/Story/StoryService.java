package com.brunoam.text_game_engine.Story;

import com.brunoam.text_game_engine.Story.DTO.CreateStoryDTO;
import com.brunoam.text_game_engine.Story.DTO.MinimalStoryDTO;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
class StoryService {

    private final StoryRepository storyRepository;

    public void createStory(CreateStoryDTO storyDTO) {
        log.info("Creating story with name: {}", storyDTO.title());



        log.info("Story with name: {} created successfully.", storyDTO.title());
    }

    public List<MinimalStoryDTO> getStories() {
        log.info("Retrieving all stories from the database");
        return storyRepository.findAllByOrderByTitleAsc().stream()
                .map(story -> new MinimalStoryDTO(story.getId(), story.getTitle()))
                .toList();
    }
}
