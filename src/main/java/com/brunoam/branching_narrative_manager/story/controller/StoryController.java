package com.brunoam.branching_narrative_manager.story.controller;

import com.brunoam.branching_narrative_manager.shared.dto.SearchDTO;
import com.brunoam.branching_narrative_manager.shared.dto.PageableResultDTO;
import com.brunoam.branching_narrative_manager.story.dto.CreateStoryDTO;
import com.brunoam.branching_narrative_manager.story.dto.MinimalStoryDTO;
import com.brunoam.branching_narrative_manager.story.StoryFacade;
import com.brunoam.branching_narrative_manager.story.dto.StoryDashboardDTO;
import com.brunoam.branching_narrative_manager.story.dto.UpdateStoryDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.ser.jdk.UUIDSerializer;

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

    @GetMapping("/minimal/{storyId}")
    public ResponseEntity<MinimalStoryDTO> getMinimalStory(@PathVariable UUID storyId) {
        log.info("Received request to get minimal story with ID: {}", storyId);

        MinimalStoryDTO story = storyFacade.getMinimalStory(storyId);

        return ResponseEntity.ok(story);
    }

    @PutMapping("/{storyId}")
    public ResponseEntity<String> updateStory(@PathVariable UUID storyId, @RequestBody @Valid UpdateStoryDTO updateStoryDTO) {
        log.info("Received request to update story with ID: {}", updateStoryDTO.id());

        updateStoryDTO = updateStoryDTO.toBuilder().id(storyId).build();

        storyFacade.updateStory(updateStoryDTO);

        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{storyId}")
    public ResponseEntity<String> deleteStory(@PathVariable UUID storyId) {
        log.info("Received request to delete story with ID: {}", storyId);

        storyFacade.deleteStory(storyId);

        return ResponseEntity.ok().build();
    }

    @GetMapping("/{storyId}/export")
    public ResponseEntity<byte[]> export(@PathVariable UUID storyId, @RequestParam String format) throws Exception {
        log.info("Received request to export to {} story with ID: {}", format, storyId);


        byte[] file = storyFacade.export(storyId, format);
        boolean pdf = format.equals("pdf");
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=livro." + format)
                .contentType(MediaType.parseMediaType(pdf
                        ? "application/pdf"
                        : "application/vnd.openxmlformats-officedocument.wordprocessingml.document"))
                .body(file);
    }

}
