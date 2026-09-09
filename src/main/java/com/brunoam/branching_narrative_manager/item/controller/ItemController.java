package com.brunoam.branching_narrative_manager.item.controller;

import com.brunoam.branching_narrative_manager.item.ItemFacade;
import com.brunoam.branching_narrative_manager.item.dto.ItemDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/items")
@RequiredArgsConstructor
public class ItemController {
    private final ItemFacade itemFacade;

    @PostMapping
    public ResponseEntity<String> createItem(@Valid @RequestBody ItemDTO itemDTO) {
        log.info("Received request to create a new item: {}", itemDTO);

        itemFacade.createItem(itemDTO);

        return ResponseEntity.ok().build();
    }

    @GetMapping("/{itemId}")
    public ResponseEntity<ItemDTO> getItemById(@PathVariable UUID itemId) {
        log.info("Received request to get item with ID: {}", itemId);

        ItemDTO item = itemFacade.getItem(itemId);

        return ResponseEntity.ok(item);
    }

    @PutMapping("/{itemId}")
    public ResponseEntity<ItemDTO> updateItem(@PathVariable UUID itemId, @Valid @RequestBody ItemDTO itemDTO) {
        log.info("Received request to update item with ID: {}", itemId);

        ItemDTO updatedItem = itemFacade.updateItem(itemId, itemDTO);

        return ResponseEntity.ok(updatedItem);
    }
}
