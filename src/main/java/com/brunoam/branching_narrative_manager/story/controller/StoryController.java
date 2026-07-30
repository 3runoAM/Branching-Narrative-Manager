package com.brunoam.branching_narrative_manager.story.controller;

import com.brunoam.branching_narrative_manager.compartilhado.dto.SearchDTO;
import com.brunoam.branching_narrative_manager.compartilhado.dto.PageableResultDTO;
import com.brunoam.branching_narrative_manager.story.dto.CreateStoryDTO;
import com.brunoam.branching_narrative_manager.story.dto.MinimalStoryDTO;
import com.brunoam.branching_narrative_manager.story.StoryFacade;
import com.brunoam.branching_narrative_manager.story.dto.StoryDashboardDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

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

    @PostMapping("/search")
    public ResponseEntity<PageableResultDTO<List<MinimalStoryDTO>>> searchStories(@RequestBody @Valid SearchDTO searchDTO) {
        log.info("Received request to searchStories stories with term: {}", searchDTO.searchTerm());

        PageableResultDTO<List<MinimalStoryDTO>> result = storyFacade.searchStories(searchDTO);

        return ResponseEntity.ok(result);
    }

    @GetMapping("/{storyId}")
    public ResponseEntity<StoryDashboardDTO> getStory(@PathVariable UUID storyId) {
        log.info("Received request to get story with ID: {}", storyId);

        StoryDashboardDTO dashboard = storyFacade.getStory(storyId);

        return ResponseEntity.ok(dashboard);
    }
}
