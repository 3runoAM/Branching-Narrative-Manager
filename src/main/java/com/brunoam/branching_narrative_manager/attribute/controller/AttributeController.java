package com.brunoam.branching_narrative_manager.attribute.controller;

import com.brunoam.branching_narrative_manager.attribute.AttributeFacade;
import com.brunoam.branching_narrative_manager.attribute.dto.AttributeDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/attribute")
@RequiredArgsConstructor
public class AttributeController {

    private final AttributeFacade attributeFacade;

    //create
    @PostMapping
    public ResponseEntity<String> createAttribute(@Valid @RequestBody AttributeDTO attributeDTO) {
        log.info("Received request to create attribute: {}", attributeDTO);

        attributeFacade.createAttribute(attributeDTO);

        return ResponseEntity.ok().build();
    }

    //get all

    //get by id
    @GetMapping("/{attributeId}")
    public ResponseEntity<AttributeDTO> getAttributeById(@PathVariable UUID attributeId) {
        log.info("Received request to get attribute by ID: {}", attributeId);

        AttributeDTO attributeDTO = attributeFacade.getAttributeById(attributeId);

        return ResponseEntity.ok(attributeDTO);
    }

    // Update

    // Delete
    @DeleteMapping("/{attributeId}")
    public ResponseEntity<String> deleteAttribute(@PathVariable UUID attributeId) {
        log.info("Received request to delete attribute by ID: {}", attributeId);

        attributeFacade.deleteAttribute(attributeId);

        return ResponseEntity.ok().build();
    }
}
