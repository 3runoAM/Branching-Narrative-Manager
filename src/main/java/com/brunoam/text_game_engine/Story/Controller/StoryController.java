package com.brunoam.text_game_engine.story.controller;

import com.brunoam.text_game_engine.story.dto.CreateStoryDTO;
import com.brunoam.text_game_engine.story.dto.MinimalStoryDTO;
import com.brunoam.text_game_engine.story.StoryFacade;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/story")
public class StoryController {

    private final StoryFacade storyFacade;

    @PostMapping
    public ResponseEntity<String> createStory(@Valid @RequestBody CreateStoryDTO storyDTO) {
        log.info("Received request to create story with title: {}", storyDTO.title());

        storyFacade.createStory(storyDTO);

        return ResponseEntity.ok().build();
    }

    @GetMapping("/mystories")
    public ResponseEntity<List<MinimalStoryDTO>> getStories() {
        log.info("Received request to get the users stories");

        List<MinimalStoryDTO> myStories = storyFacade.getStories();

        return ResponseEntity.ok(myStories);
    }
}
