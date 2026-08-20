package com.brunoam.branching_narrative_manager.paragraph.controller;

import com.brunoam.branching_narrative_manager.paragraph.dto.MinimalParagraphDTO;
import com.brunoam.branching_narrative_manager.paragraph.dto.ParagraphByStoryIdSearchDTO;
import com.brunoam.branching_narrative_manager.paragraph.dto.ParagraphDTO;
import com.brunoam.branching_narrative_manager.paragraph.ParagraphFacade;
import com.brunoam.branching_narrative_manager.paragraph.dto.ToWriteParagraphsDTOSSearch;
import com.brunoam.branching_narrative_manager.shared.dto.PageableResultDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/paragraph")
@RequiredArgsConstructor
public class ParagraphController {

    private final ParagraphFacade paragraphFacade;

    @PostMapping("/{storyId}/all")
    public ResponseEntity<PageableResultDTO<List<MinimalParagraphDTO>>> searchParagraphsByStory(@PathVariable UUID storyId, @RequestBody ParagraphByStoryIdSearchDTO searchDTO) {
        log.info("Received request to get paragraphs for story with ID: {}", storyId);

        searchDTO = searchDTO.toBuilder().storyId(storyId).build();

        PageableResultDTO<List<MinimalParagraphDTO>> paragraphs = paragraphFacade.searchParagraphsByStory(searchDTO);

        return ResponseEntity.ok(paragraphs);
    }

    @PostMapping("/{storyId}/to-write")
    public ResponseEntity<PageableResultDTO<List<Integer>>> toWriteParagraphsByStory(@PathVariable UUID storyId, @RequestBody ToWriteParagraphsDTOSSearch searchDTO) {
        log.info("Received request to write paragraphs for story with ID: {}", storyId);

        searchDTO = searchDTO.toBuilder().storyId(storyId).build();

        PageableResultDTO<List<Integer>> paragraphs = paragraphFacade.toWriteParagraphsByStory(searchDTO);

        return ResponseEntity.ok(paragraphs);
    }

    @PostMapping
    public ResponseEntity<String> createParagraph(@Valid @RequestBody ParagraphDTO paragraphDTO) {
        paragraphFacade.createParagraph(paragraphDTO);

        return ResponseEntity.ok().build();
    }
}
