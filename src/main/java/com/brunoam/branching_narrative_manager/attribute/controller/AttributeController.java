package com.brunoam.branching_narrative_manager.attribute.controller;

import com.brunoam.branching_narrative_manager.attribute.AttributeFacade;
import com.brunoam.branching_narrative_manager.attribute.dto.AttributeByStoryIdSearchDTO;
import com.brunoam.branching_narrative_manager.attribute.dto.AttributeDTO;
import com.brunoam.branching_narrative_manager.attribute.dto.MinimalAttributeSelectDTO;
import com.brunoam.branching_narrative_manager.attribute.dto.ParagraphsByAttributeIdSearchDTO;
import com.brunoam.branching_narrative_manager.paragraph.dto.MinimalParagraphDTO;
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
@RequestMapping("/attribute")
@RequiredArgsConstructor
public class AttributeController {

    private final AttributeFacade attributeFacade;

    @PostMapping
    public ResponseEntity<String> createAttribute(@Valid @RequestBody AttributeDTO attributeDTO) {
        log.info("Received request to create attribute: {}", attributeDTO);

        attributeFacade.createAttribute(attributeDTO);

        return ResponseEntity.ok().build();
    }

    @PostMapping("/{storyId}/all")
    public ResponseEntity<PageableResultDTO<List<AttributeDTO>>> searchAttributes(@PathVariable UUID storyId, @RequestBody AttributeByStoryIdSearchDTO searchDTO) {
        log.info("Received request to search attributes with criteria: {}", searchDTO);

        searchDTO = searchDTO.toBuilder().storyId(storyId).build();

        PageableResultDTO<List<AttributeDTO>> result = attributeFacade.searchAttributes(searchDTO);

        return ResponseEntity.ok(result);
    }

    @GetMapping("/{storyId}/all-minimal")
    public ResponseEntity<List<MinimalAttributeSelectDTO>> getAllMinimalAttributesByStoryId(@PathVariable UUID storyId) {
        log.info("Received request to get all minimal attributes for story with ID: {}", storyId);

        List<MinimalAttributeSelectDTO> attributes = attributeFacade.getAllMinimalAttributesByStoryId(storyId);

        return ResponseEntity.ok(attributes);
    }

    @GetMapping("/{attributeId}")
    public ResponseEntity<AttributeDTO> getAttributeById(@PathVariable UUID attributeId) {
        log.info("Received request to get attribute by ID: {}", attributeId);

        AttributeDTO attributeDTO = attributeFacade.getAttributeById(attributeId);

        return ResponseEntity.ok(attributeDTO);
    }

    @PostMapping("/{attributeId}/related-paragraphs")
    public ResponseEntity<PageableResultDTO<List<MinimalParagraphDTO>>> findParagraphsByAttributeId(@PathVariable @Valid UUID attributeId, ParagraphsByAttributeIdSearchDTO searchDTO) {
        log.info("Received request to find paragraphs by attribute ID: {}", searchDTO.attributeId());

        searchDTO = searchDTO.toBuilder().attributeId(attributeId).build();

        PageableResultDTO<List<MinimalParagraphDTO>> result = attributeFacade.findParagraphsByAttributeId(searchDTO);

        return ResponseEntity.ok(result);
    }

    @PutMapping("/{attributeId}")
    public ResponseEntity<String> updateAttribute(@PathVariable UUID attributeId, @Valid @RequestBody AttributeDTO attributeDTO) {
        log.info("Received request to update attribute by ID: {}", attributeId);

        attributeDTO = attributeDTO.toBuilder().attributeId(attributeId).build();

        attributeFacade.updateAttribute(attributeId, attributeDTO);

        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{attributeId}")
    public ResponseEntity<String> deleteAttribute(@PathVariable UUID attributeId) {
        log.info("Received request to delete attribute by ID: {}", attributeId);

        attributeFacade.deleteAttribute(attributeId);

        return ResponseEntity.ok().build();
    }
}
