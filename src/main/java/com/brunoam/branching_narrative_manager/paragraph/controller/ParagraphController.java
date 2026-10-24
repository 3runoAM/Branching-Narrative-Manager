package com.brunoam.branching_narrative_manager.paragraph.controller;

import com.brunoam.branching_narrative_manager.paragraph.dto.*;
import com.brunoam.branching_narrative_manager.paragraph.ParagraphFacade;
import com.brunoam.branching_narrative_manager.shared.dto.PageableResultDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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

    @PostMapping
    public ResponseEntity<String> createParagraph(@Valid @RequestBody ParagraphDTO paragraphDTO) {
        log.info("Received request to create a new paragraph {}, for the story with ID: {}", paragraphDTO, paragraphDTO.storyId());

        paragraphFacade.createParagraph(paragraphDTO);

        return ResponseEntity.ok().build();
    }

    @GetMapping("/{paragraphId}")
    public ResponseEntity<ParagraphDTO> getParagraphById(@Valid @PathVariable UUID paragraphId) {
        log.info("Received request to get paragraph with ID: {}", paragraphId);

        ParagraphDTO paragraphDTO = paragraphFacade.getParagraphById(paragraphId);

        log.info("Returning paragraph with ID: {}\n{}", paragraphId, paragraphDTO);

        return ResponseEntity.ok(paragraphDTO);
    }

    @GetMapping("/{paragraphId}/full")
    public ResponseEntity<FullParagraphDTO> getFullParagraphById(@Valid @PathVariable UUID paragraphId) {
        log.info("Received request to get full paragraph with ID: {}", paragraphId);

        FullParagraphDTO fullParagraphDTO = paragraphFacade.getFullParagraphById(paragraphId);

        log.info("Returning full paragraph with ID: {}\n{}", paragraphId, fullParagraphDTO);

        return ResponseEntity.ok(fullParagraphDTO);
    }

    @PostMapping("/{storyId}/all")
    public ResponseEntity<PageableResultDTO<List<MinimalParagraphDTO>>> searchParagraphsByStory(@PathVariable UUID storyId, @RequestBody ParagraphByStoryIdSearchDTO searchDTO) {
        log.info("Received request to get paragraphs for story with ID: {} and dto: {}", storyId, searchDTO);

        searchDTO = searchDTO.toBuilder().storyId(storyId).build();

        PageableResultDTO<List<MinimalParagraphDTO>> paragraphs = paragraphFacade.searchParagraphsByStory(searchDTO);

        return ResponseEntity.ok(paragraphs);
    }

    @PostMapping("/{storyId}/orphan")
    public ResponseEntity<PageableResultDTO<List<Integer>>> searchOrphanChoicesByStory(@PathVariable UUID storyId, @RequestBody OrphanChoicesByStorySearchDTO searchDTO) {
        log.info("Received request to write paragraphs for story with ID: {}", storyId);

        searchDTO = searchDTO.toBuilder().storyId(storyId).build();

        PageableResultDTO<List<Integer>> paragraphs = paragraphFacade.orphanChoicesByStory(searchDTO);

        return ResponseEntity.ok(paragraphs);
    }

    @PutMapping("{paragraphId}")
    public ResponseEntity<String> updateParagraph(@Valid @PathVariable UUID paragraphId, @Valid @RequestBody ParagraphDTO paragraphDTO) {
        log.info("Received request to update paragraph with ID: {}", paragraphId);

        paragraphFacade.updateParagraph(paragraphId, paragraphDTO);

        return ResponseEntity.ok().build();
    }

    @DeleteMapping("{paragraphId}")
    public ResponseEntity<String> deleteParagraph(@Valid @PathVariable UUID paragraphId) {
        log.info("Received request to delete paragraph with ID: {}", paragraphId);

        paragraphFacade.deleteParagraph(paragraphId);

        return ResponseEntity.ok().build();
    }
}
