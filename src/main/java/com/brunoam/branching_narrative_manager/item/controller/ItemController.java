package com.brunoam.branching_narrative_manager.item.controller;

import com.brunoam.branching_narrative_manager.item.ItemFacade;
import com.brunoam.branching_narrative_manager.item.dto.ItemByStoryIdSearchDTO;
import com.brunoam.branching_narrative_manager.item.dto.ItemDTO;
import com.brunoam.branching_narrative_manager.item.dto.MinimalItemDTO;
import com.brunoam.branching_narrative_manager.item.dto.MinimalSelectItemDTO;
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
@RequestMapping("/item")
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

    @GetMapping("/{storyId}/all-minimal")
    public ResponseEntity<List<MinimalSelectItemDTO>> getAllMinimalItemsByStoryId(@PathVariable UUID storyId) {
        log.info("Received request to get all minimal items for story with ID: {}", storyId);

        List<MinimalSelectItemDTO> items = itemFacade.getAllMinimalItemsByStoryId(storyId);

        return ResponseEntity.ok(items);
    }

    @PostMapping("/{storyId}/all")
    public ResponseEntity<PageableResultDTO<List<MinimalItemDTO>>> searchItemsByStory(@PathVariable UUID storyId, @RequestBody ItemByStoryIdSearchDTO searchDTO) {
        log.info("Received request to get items for story with ID: {}", searchDTO);

        PageableResultDTO<List<MinimalItemDTO>> items = itemFacade.searchItemsByStory(storyId, searchDTO);

        return ResponseEntity.ok(items);
    }

    @PutMapping("/{itemId}")
    public ResponseEntity<ItemDTO> updateItem(@PathVariable UUID itemId, @Valid @RequestBody ItemDTO itemDTO) {
        log.info("Received request to update item with ID: {}", itemId);

        ItemDTO updatedItem = itemFacade.updateItem(itemId, itemDTO);

        return ResponseEntity.ok(updatedItem);
    }

    @DeleteMapping("/{itemId}")
    public ResponseEntity<Void> deleteItem(@PathVariable UUID itemId) {
        log.info("Received request to delete item with ID: {}", itemId);

        itemFacade.deleteItem(itemId);

        return ResponseEntity.noContent().build();
    }
}
